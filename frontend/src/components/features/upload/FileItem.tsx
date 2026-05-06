import React from 'react';
import type { UploadFileItem } from '../../../types/upload';
import { formatBytes, formatTimeSeconds } from '../../../lib/utils/format';

interface Props {
  item: UploadFileItem;
  onStart: (id: string) => void;
  onCancel: (id: string) => void;
  onRetry: (id: string) => void;
  onRemove: (id: string) => void;
}

export const FileItem: React.FC<Props> = ({ item, onStart, onCancel, onRetry, onRemove }) => {
  const speed = 200 * 1024; // mock 200KB/s for ETA display without server timings
  const bytesLeft = Math.max(0, item.size - Math.round((item.progress / 100) * item.size));
  const eta = bytesLeft / speed;

  return (
    <li className="flex items-center justify-between gap-3 p-3 bg-white dark:bg-[#071022] border border-gray-100 dark:border-[#1e293b] rounded">
      <div className="flex items-center gap-3 min-w-0">
        <div className="w-10 h-10 bg-gray-100 dark:bg-[#0b1220] rounded flex items-center justify-center text-sm font-medium">ZIP</div>
        <div className="min-w-0">
          <div className="text-sm font-medium truncate">{item.name}</div>
          <div className="text-xs text-gray-500 dark:text-gray-400">{formatBytes(item.size)}</div>
        </div>
      </div>

      <div className="flex items-center gap-3">
        <div className="w-40">
          <div className="h-2 bg-gray-200 dark:bg-[#0b1220] rounded overflow-hidden">
            <div className="h-2 bg-blue-600" style={{ width: `${item.progress}%` }} />
          </div>
          <div className="text-xs text-gray-500 mt-1">{item.progress}% • ETA {formatTimeSeconds(eta)}</div>
        </div>

        <div className="flex items-center gap-2">
          {item.status === 'queued' && (
            <button onClick={() => onStart(item.id)} className="px-3 py-1 bg-blue-600 text-white rounded">Upload</button>
          )}
          {item.status === 'uploading' && (
            <button onClick={() => onCancel(item.id)} className="px-3 py-1 bg-red-500 text-white rounded">Cancel</button>
          )}
          {item.status === 'error' && (
            <>
              <button onClick={() => onRetry(item.id)} className="px-3 py-1 bg-yellow-500 text-white rounded">Retry</button>
              <button onClick={() => onRemove(item.id)} className="px-3 py-1 bg-gray-100 dark:bg-[#0b1220] rounded">Remove</button>
            </>
          )}
          {item.status === 'success' && (
            <button onClick={() => onRemove(item.id)} className="px-3 py-1 bg-green-600 text-white rounded">Done</button>
          )}
        </div>
      </div>
    </li>
  );
};
