export type ToastVariant = 'success' | 'error' | 'info' | 'warning';

export interface ToastMessage {
  id: string;
  title: string;
  description?: string;
  variant: ToastVariant;
  durationMs?: number;
}

export interface ToastInput extends Omit<ToastMessage, 'id'> {
  id?: string;
}

export const TOAST_EVENT_NAME = 'autodoc:toast';

function createToastId() {
  if (typeof crypto !== 'undefined' && typeof crypto.randomUUID === 'function') {
    return crypto.randomUUID();
  }

  return `toast_${Math.random().toString(36).slice(2, 10)}`;
}

export function emitToast(input: ToastInput) {
  const toast: ToastMessage = {
    id: input.id ?? createToastId(),
    title: input.title,
    description: input.description,
    variant: input.variant,
    durationMs: input.durationMs ?? 4000,
  };

  if (typeof window !== 'undefined') {
    window.dispatchEvent(new CustomEvent<ToastMessage>(TOAST_EVENT_NAME, { detail: toast }));
  }

  return toast;
}

export function subscribeToasts(handler: (toast: ToastMessage) => void) {
  if (typeof window === 'undefined') {
    return () => undefined;
  }

  const listener = (event: Event) => {
    const customEvent = event as CustomEvent<ToastMessage>;
    handler(customEvent.detail);
  };

  window.addEventListener(TOAST_EVENT_NAME, listener);
  return () => window.removeEventListener(TOAST_EVENT_NAME, listener);
}
