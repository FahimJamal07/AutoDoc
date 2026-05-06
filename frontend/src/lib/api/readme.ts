import type {
  BackendReadmeDownloadRequest,
  BackendReadmeGenerationResponse,
  BackendReadmeGenerateRequest,
  BackendReadmeHistoryResponse,
  BackendReadmeRetrieveResponse,
  BackendReadmeUpdateRequest,
  GenerationHistoryItem,
  GenerationStatus,
  ReadmeDocument,
  SpringPageResponse,
} from '../../types/autodoc';
import { apiRequest } from './client';
import { readmeQueryKeys } from './query-client';

export interface ReadmeDownloadResult {
  blob: Blob;
  filename: string;
  mimeType: string;
}

export interface ReadmePreviewMetadata {
  generatedAt?: string;
  generationMethod?: 'auto' | 'manual';
  lastEditedAt?: string;
}

export interface GenerateReadmeVariables extends BackendReadmeGenerateRequest {
  tone?: string | null;
  includeBadges?: boolean | null;
}

export interface SaveReadmeVariables extends BackendReadmeUpdateRequest {
  readmeId: string | number;
  title?: string | null;
  projectId?: string | number;
}

function normalizeReadmeStatus(status?: string | null): GenerationStatus {
  const normalized = (status ?? '').trim().toLowerCase();

  if (normalized === 'success' || normalized === 'completed' || normalized === 'done') {
    return 'completed';
  }

  if (normalized === 'failed' || normalized === 'error') {
    return 'failed';
  }

  if (normalized === 'queued' || normalized === 'pending') {
    return 'queued';
  }

  if (normalized === 'processing' || normalized === 'in_progress' || normalized === 'in-progress' || normalized === 'partial') {
    return 'processing';
  }

  return 'completed';
}

export function readmeFromApi(readme: BackendReadmeRetrieveResponse | BackendReadmeGenerationResponse): ReadmeDocument {
  const markdown = 'markdownContent' in readme ? readme.markdownContent : readme.readmeContent;
  const updatedAt = 'updatedAt' in readme && readme.updatedAt ? readme.updatedAt : 'generatedAt' in readme && readme.generatedAt ? readme.generatedAt : new Date().toISOString();

  return {
    id: String(readme.id ?? readme.projectId),
    projectId: String(readme.projectId),
    title: 'title' in readme && readme.title ? readme.title : 'README',
    markdown,
    version: 'versionNumber' in readme && typeof readme.versionNumber === 'number' ? readme.versionNumber : 1,
    status: normalizeReadmeStatus('status' in readme ? readme.status : 'completed'),
    createdAt: updatedAt,
    updatedAt,
  };
}

export function historyFromApi(history: BackendReadmeHistoryResponse, readmeId: string | number): GenerationHistoryItem {
  return {
    id: String(history.historyId),
    projectId: String(readmeId),
    readmeId: null,
    status: normalizeReadmeStatus(history.status) as GenerationHistoryItem['status'],
    startedAt: history.generatedAt,
    completedAt: history.generatedAt,
    errorMessage: history.errorMessage ?? null,
  };
}

export async function fetchReadme(readmeId: string | number): Promise<ReadmeDocument> {
  const response = await apiRequest<BackendReadmeRetrieveResponse>({
    url: `/readme/${readmeId}`,
    method: 'GET',
  });

  return readmeFromApi(response);
}

export async function fetchCurrentReadmeByProject(projectId: string | number): Promise<ReadmeDocument> {
  const response = await apiRequest<BackendReadmeRetrieveResponse>({
    url: `/readme/project/${projectId}/current`,
    method: 'GET',
  });

  return readmeFromApi(response);
}

export async function generateReadme(input: GenerateReadmeVariables): Promise<ReadmeDocument> {
  const response = await apiRequest<BackendReadmeGenerationResponse>({
    url: '/readme/generate',
    method: 'POST',
    data: {
      projectId: input.projectId,
      template: input.template,
      tone: input.tone ?? null,
      includeBadges: input.includeBadges ?? null,
    },
  });

  return readmeFromApi({
    id: response.projectId,
    projectId: response.projectId,
    title: 'README',
    markdownContent: response.readmeContent,
    versionNumber: 1,
    updatedAt: response.generatedAt ?? new Date().toISOString(),
  });
}

export async function saveReadme(input: SaveReadmeVariables): Promise<ReadmeDocument> {
  const response = await apiRequest<BackendReadmeRetrieveResponse>({
    url: `/readme/${input.readmeId}`,
    method: 'PUT',
    data: {
      markdownContent: input.markdownContent,
      etag: input.etag ?? null,
      changeDescription: input.changeDescription ?? null,
      skipHtmlGeneration: input.skipHtmlGeneration ?? false,
    } satisfies BackendReadmeUpdateRequest,
  });

  return readmeFromApi(response);
}

export async function fetchReadmeHistory(readmeId: string | number): Promise<GenerationHistoryItem[]> {
  const response = await apiRequest<SpringPageResponse<BackendReadmeHistoryResponse>>({
    url: `/readme/${readmeId}/history`,
    method: 'GET',
  });

  return response.content.map((item) => historyFromApi(item, readmeId));
}

export async function downloadReadme(readmeId: string | number, options: BackendReadmeDownloadRequest): Promise<ReadmeDownloadResult> {
  const response = await apiRequest<Blob>({
    url: `/readme/${readmeId}/download`,
    method: 'POST',
    data: options,
    responseType: 'blob',
    headers: {
      Accept: options.format === 'pdf' ? 'application/pdf' : 'text/plain, text/html, application/json',
    },
  });

  return {
    blob: response,
    filename: `readme.${options.format}`,
    mimeType:
      options.format === 'pdf'
        ? 'application/pdf'
        : options.format === 'html'
          ? 'text/html'
          : 'text/markdown',
  };
}

export async function previewReadme(readmeId: string | number) {
  const response = await apiRequest<{ markdownContent: string; renderedHtml?: string | null; updatedAt: string; title?: string }>({
    url: `/readme/${readmeId}/preview`,
    method: 'GET',
  });

  const metadata: ReadmePreviewMetadata = {
    generatedAt: response.updatedAt,
    generationMethod: 'auto',
    lastEditedAt: response.updatedAt,
  };

  return {
    markdown: response.markdownContent,
    renderedHtml: response.renderedHtml ?? null,
    metadata,
    title: response.title ?? 'README',
  };
}

export const readmeKeys = readmeQueryKeys;

// Start an async generation task and return taskId
export async function startGenerationTask(input: GenerateReadmeVariables): Promise<string> {
  const response = await apiRequest<{ taskId: string }>({
    url: '/readmes/generate/task',
    method: 'POST',
    data: input,
  })
  // backend returns taskId in body
  return response as unknown as string
}

export async function cancelGenerationTask(taskId: string): Promise<boolean> {
  const response = await apiRequest<string>({
    url: `/readmes/generate/${taskId}/cancel`,
    method: 'DELETE',
  })
  return response === 'cancelled'
}

export function generationEventsUrl(taskId: string) {
  return `/readmes/generate/events/${taskId}`
}
