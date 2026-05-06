import React from 'react';
import { FileDropzone } from './FileDropzone';
import { FileItem } from './FileItem';
import { FileTreePreview } from './FileTreePreview';
import { useFileUpload } from '../../../hooks/useFileUpload';

export const FileUpload: React.FC = () => {
  const { items, addFiles, startUpload, startAll, cancelUpload, retry, remove, clearAll } = useFileUpload();

  return (
    <div className="space-y-4">
      <FileDropzone onFiles={(f) => addFiles(f)} accept=".zip,.tar,.gz" multiple={true} />

      <div className="flex items-center justify-between">
        <div className="text-sm text-gray-600">{items.length} file(s) ready</div>
        <div className="flex items-center gap-2">
          <button onClick={() => startAll()} className="px-3 py-2 bg-blue-600 text-white rounded">Upload all</button>
          <button onClick={() => clearAll()} className="px-3 py-2 bg-gray-100 dark:bg-[#0b1220] rounded">Clear</button>
        </div>
      </div>

      <ul className="space-y-2">
        {items.map((it) => (
          <FileItem key={it.id} item={it} onStart={startUpload} onCancel={cancelUpload} onRetry={retry} onRemove={remove} />
        ))}
      </ul>

      <div>
        <h3 className="text-lg font-semibold mb-2">Post-upload</h3>
        {/* show file tree for the first successful upload as an example */}
        <FileTreePreview tree={items.find((i) => i.status === 'success')?.result?.fileTree} />

        <div className="mt-3 flex gap-2">
          <button className="px-4 py-2 bg-blue-600 text-white rounded">Next</button>
          <button className="px-4 py-2 bg-gray-100 dark:bg-[#0b1220] rounded">Cancel</button>
        </div>
      </div>
    </div>
  );
};
