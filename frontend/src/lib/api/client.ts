import axios, { AxiosError, type AxiosInstance, type AxiosRequestConfig, type AxiosResponse } from 'axios';
import type { ApiEnvelope, ApiRequestOptions, NormalizedApiError } from '../../types/autodoc';
import { emitToast } from '../notifications/toast';
import { useApiRequestStore } from './request-state';

const DEFAULT_RETRY_COUNT = 2;
const DEFAULT_RETRY_DELAY_MS = 450;

type RequestConfig = AxiosRequestConfig & {
  __retryCount?: number;
};

function createRequestId() {
  if (typeof crypto !== 'undefined' && typeof crypto.randomUUID === 'function') {
    return crypto.randomUUID();
  }

  return `req_${Math.random().toString(36).slice(2, 10)}`;
}

function sleep(ms: number) {
  return new Promise((resolve) => globalThis.setTimeout(resolve, ms));
}

function stripUndefined<T>(value: T): T {
  if (Array.isArray(value)) {
    return value.map((entry) => stripUndefined(entry)) as T;
  }

  if (value && typeof value === 'object') {
    const result: Record<string, unknown> = {};
    Object.entries(value as Record<string, unknown>).forEach(([key, entry]) => {
      if (entry !== undefined) {
        result[key] = stripUndefined(entry);
      }
    });
    return result as T;
  }

  return value;
}

function extractPayload<T>(payload: T | ApiEnvelope<T>) {
  if (payload && typeof payload === 'object' && 'data' in (payload as ApiEnvelope<T>)) {
    return (payload as ApiEnvelope<T>).data;
  }

  return payload as T;
}

function isRetryableStatus(status?: number) {
  return status === 408 || status === 425 || status === 429 || (typeof status === 'number' && status >= 500 && status < 600);
}

function isRetryableError(error: unknown) {
  if (!axios.isAxiosError(error)) {
    return false;
  }

  if (!error.response) {
    return true;
  }

  return isRetryableStatus(error.response.status);
}

export function toNormalizedApiError(error: unknown): NormalizedApiError {
  if (error && typeof error === 'object' && 'status' in error && 'message' in error) {
    const maybeError = error as Partial<NormalizedApiError>;

    if (typeof maybeError.message === 'string') {
      return {
        status: typeof maybeError.status === 'number' ? maybeError.status : 0,
        code: typeof maybeError.code === 'string' ? maybeError.code : 'HTTP_ERROR',
        message: maybeError.message,
        correlationId: maybeError.correlationId,
        fieldErrors: maybeError.fieldErrors,
        isNetworkError: maybeError.isNetworkError,
        retryable: maybeError.retryable,
      };
    }
  }

  if (axios.isAxiosError(error)) {
    const axiosError = error as AxiosError<any>;
    const status = axiosError.response?.status ?? 0;
    const payload = axiosError.response?.data ?? {};
    const messageFromPayload = payload?.message || payload?.error || payload?.detail;
    return {
      status,
      code: payload?.code || payload?.errorCode || (status === 0 ? 'NETWORK_ERROR' : 'HTTP_ERROR'),
      message:
        typeof messageFromPayload === 'string' && messageFromPayload.trim()
          ? messageFromPayload
          : status === 0
            ? 'Network error. Please check your connection and try again.'
            : `Request failed with status ${status}.`,
      correlationId: payload?.correlationId,
      fieldErrors: Array.isArray(payload?.fieldErrors) ? payload.fieldErrors : undefined,
      isNetworkError: !axiosError.response,
      retryable: !axiosError.response ? true : isRetryableStatus(status),
    };
  }

  if (error instanceof Error) {
    return {
      status: 0,
      code: 'UNKNOWN_ERROR',
      message: error.message || 'Unexpected error occurred.',
      isNetworkError: false,
      retryable: false,
    };
  }

  return {
    status: 0,
    code: 'UNKNOWN_ERROR',
    message: 'Unexpected error occurred.',
    isNetworkError: false,
    retryable: false,
  };
}

export function getFriendlyApiErrorMessage(error: unknown, fallback = 'Something went wrong. Please try again.') {
  const normalized = toNormalizedApiError(error);

  if (normalized.fieldErrors?.length) {
    return normalized.fieldErrors[0]?.message ?? normalized.message ?? fallback;
  }

  if (normalized.isNetworkError) {
    return 'Network error. Check your connection and try again.';
  }

  return normalized.message || fallback;
}

export const apiClient: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_URL ?? '/api',
  timeout: 30000,
  headers: {
    Accept: 'application/json',
  },
});

apiClient.interceptors.request.use((config) => {
  const requestConfig = config as RequestConfig;
  requestConfig.headers = requestConfig.headers ?? {};
  requestConfig.headers['X-Request-Id'] = createRequestId();

  if (requestConfig.data !== undefined) {
    requestConfig.data = stripUndefined(requestConfig.data);
  }

  return requestConfig;
});

apiClient.interceptors.response.use((response: AxiosResponse) => {
  response.data = extractPayload(response.data);
  return response;
});

export async function apiRequest<T>(config: AxiosRequestConfig, options?: ApiRequestOptions): Promise<T> {
  const retryCount = options?.retry ?? DEFAULT_RETRY_COUNT;
  const retryDelayMs = options?.retryDelayMs ?? DEFAULT_RETRY_DELAY_MS;

  let lastError: unknown;

  for (let attempt = 0; attempt <= retryCount; attempt += 1) {
    const requestId = createRequestId();
    useApiRequestStore.getState().beginRequest({
      id: requestId,
      method: config.method?.toUpperCase(),
      url: config.url,
      startedAt: Date.now(),
    });

    try {
      const response = await apiClient.request<T>(config);
      return response.data;
    } catch (error) {
      lastError = error;
      const normalized = toNormalizedApiError(error);

      if (attempt < retryCount && normalized.retryable) {
        await sleep(retryDelayMs * (attempt + 1));
        continue;
      }

      throw normalized;
    } finally {
      useApiRequestStore.getState().endRequest(requestId);
    }
  }

  throw toNormalizedApiError(lastError);
}

export function notifyApiError(error: unknown, title = 'Request failed') {
  const normalized = toNormalizedApiError(error);
  emitToast({
    title,
    description: getFriendlyApiErrorMessage(normalized),
    variant: 'error',
  });
}
