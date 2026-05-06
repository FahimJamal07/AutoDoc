import type { UploadResponse } from '../../types/upload';

type ProgressCb = (loaded: number, total: number) => void;

export function uploadFileWithProgress(
  url: string,
  file: File,
  onProgress?: ProgressCb,
  signal?: AbortSignal,
): { promise: Promise<UploadResponse>; cancel: () => void } {
  const xhr = new XMLHttpRequest();
  let aborted = false;

  const promise: Promise<UploadResponse> = new Promise((resolve, reject) => {
    xhr.open('POST', url, true);

    xhr.onload = () => {
      if (xhr.status >= 200 && xhr.status < 300) {
        try {
          const json = JSON.parse(xhr.responseText || '{}');
          resolve(json as UploadResponse);
        } catch (err) {
          resolve({ id: '', message: 'Uploaded (no JSON response)' });
        }
      } else {
        reject(new Error(`Upload failed: ${xhr.status} ${xhr.statusText}`));
      }
    };

    xhr.onerror = () => reject(new Error('Network error during upload'));
    xhr.onabort = () => reject(new Error('Upload canceled'));

    if (xhr.upload && onProgress) {
      xhr.upload.onprogress = (ev) => {
        if (ev.lengthComputable) onProgress(ev.loaded, ev.total);
      };
    }

    const formData = new FormData();
    formData.append('file', file);

    // Pass through signal abort if provided
    if (signal) {
      if (signal.aborted) {
        xhr.abort();
      }
      const onAbort = () => xhr.abort();
      signal.addEventListener('abort', onAbort);
      xhr.onreadystatechange = () => {
        if (xhr.readyState === 4) signal.removeEventListener('abort', onAbort);
      };
    }

    xhr.send(formData);
  });

  return { promise, cancel: () => { aborted = true; try { xhr.abort(); } catch {} } };
}

// Helper to call backend with default URL
export function uploadToBackend(file: File, onProgress?: ProgressCb, signal?: AbortSignal) {
  const base = import.meta.env.VITE_API_URL ?? '/api';
  return uploadFileWithProgress(`${base}/projects/upload`, file, onProgress, signal);
}
