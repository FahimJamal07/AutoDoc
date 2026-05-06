export type UploadStatus = 'idle' | 'queued' | 'uploading' | 'success' | 'error' | 'canceled';

export interface UploadFileItem {
  id: string;
  file: File;
  name: string;
  size: number;
  readableSize: string;
  progress: number; // 0-100
  status: UploadStatus;
  error?: string | null;
  startedAt?: number;
  completedAt?: number;
  // response from server (e.g., extracted file tree)
  result?: any;
}

export interface FileTreeNode {
  name: string;
  path: string;
  type: 'file' | 'directory';
  children?: FileTreeNode[];
}

export interface UploadResponse {
  id: string;
  fileTree?: FileTreeNode[];
  message?: string;
}

export interface UploadOptions {
  maxSizeBytes?: number;
  allowedExtensions?: string[]; // e.g. ['.zip', '.tar.gz']
}
