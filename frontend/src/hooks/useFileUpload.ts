import { useCallback, useRef, useState } from 'react';
import type { UploadFileItem, UploadOptions, UploadResponse } from '../types/upload';
import { uploadToBackend } from '../lib/api/upload';
import { formatBytes } from '../lib/utils/format';

function genId() {
  return Math.random().toString(36).slice(2, 9);
}

const DEFAULT_OPTIONS: UploadOptions = {
  maxSizeBytes: 50 * 1024 * 1024, // 50MB
  allowedExtensions: ['.zip', '.tar.gz', '.tar', '.gz'],
};

export function useFileUpload(options?: UploadOptions) {
  const opts = { ...DEFAULT_OPTIONS, ...(options || {}) };
  const [items, setItems] = useState<UploadFileItem[]>([]);
  const controllers = useRef<Map<string, AbortController>>(new Map());

  const addFiles = useCallback((files: FileList | File[]) => {
    const list = Array.from(files);
    const newItems: UploadFileItem[] = list.map((f) => {
      const id = genId();
      const readable = formatBytes(f.size);
      let status: UploadFileItem['status'] = 'queued';
      let error: string | null = null;

      // validation
      const lower = f.name.toLowerCase();
      const okExt = opts.allowedExtensions?.some((ext) => lower.endsWith(ext));
      const okSize = !opts.maxSizeBytes || f.size <= opts.maxSizeBytes;
      if (!okExt) {
        status = 'error';
        error = 'Unsupported file type';
      }
      if (!okSize) {
        status = 'error';
        error = `File exceeds ${formatBytes(opts.maxSizeBytes ?? 0)}`;
      }

      return {
        id,
        file: f,
        name: f.name,
        size: f.size,
        readableSize: readable,
        progress: 0,
        status,
        error,
      };
    });

    setItems((s) => [...newItems, ...s]);
  }, [opts.allowedExtensions, opts.maxSizeBytes]);

  const startUpload = useCallback((id: string) => {
    const item = items.find((x) => x.id === id);
    if (!item) return;
    if (item.status === 'uploading' || item.status === 'success') return;

    const controller = new AbortController();
    controllers.current.set(id, controller);

    setItems((prev) => prev.map((it) => (it.id === id ? { ...it, status: 'uploading', progress: 0, startedAt: Date.now() } : it)));

    const { promise, cancel } = uploadToBackend(item.file, (loaded, total) => {
      const progress = Math.round((loaded / total) * 100);
      setItems((prev) => prev.map((it) => (it.id === id ? { ...it, progress } : it)));
    }, controller.signal);

    promise
      .then((res: UploadResponse) => {
        setItems((prev) => prev.map((it) => (it.id === id ? { ...it, status: 'success', progress: 100, completedAt: Date.now(), result: res } : it)));
        controllers.current.delete(id);
      })
      .catch((err: any) => {
        setItems((prev) => prev.map((it) => (it.id === id ? { ...it, status: 'error', error: err?.message ?? String(err) } : it)));
        controllers.current.delete(id);
      });

    return () => {
      cancel();
      controllers.current.delete(id);
    };
  }, [items]);

  const startAll = useCallback(() => {
    items.forEach((it) => {
      if (it.status === 'queued' || it.status === 'error') startUpload(it.id);
    });
  }, [items, startUpload]);

  const cancelUpload = useCallback((id: string) => {
    const c = controllers.current.get(id);
    if (c) {
      c.abort();
      controllers.current.delete(id);
      setItems((prev) => prev.map((it) => (it.id === id ? { ...it, status: 'canceled', error: 'Canceled by user' } : it)));
    }
  }, []);

  const retry = useCallback((id: string) => {
    setItems((prev) => prev.map((it) => (it.id === id ? { ...it, status: 'queued', error: null, progress: 0 } : it)));
    // small delay to allow state to settle
    setTimeout(() => startUpload(id), 50);
  }, [startUpload]);

  const remove = useCallback((id: string) => {
    cancelUpload(id);
    setItems((prev) => prev.filter((it) => it.id !== id));
  }, [cancelUpload]);

  const clearAll = useCallback(() => {
    controllers.current.forEach((c) => c.abort());
    controllers.current.clear();
    setItems([]);
  }, []);

  return {
    items,
    addFiles,
    startUpload,
    startAll,
    cancelUpload,
    retry,
    remove,
    clearAll,
  } as const;
}
