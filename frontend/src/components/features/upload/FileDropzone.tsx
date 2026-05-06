import React, { useRef } from 'react';

interface Props {
  onFiles: (files: FileList | File[]) => void;
  accept?: string;
  multiple?: boolean;
}

export const FileDropzone: React.FC<Props> = ({ onFiles, accept = '.zip,.tar,.gz', multiple = false }) => {
  const ref = useRef<HTMLInputElement | null>(null);
  const [drag, setDrag] = React.useState(false);

  const onSelectFiles = (files: FileList | null) => {
    if (!files) return;
    onFiles(files);
    if (ref.current) ref.current.value = '';
  };

  return (
    <div>
      <div
        role="button"
        tabIndex={0}
        onKeyDown={(e) => {
          if (e.key === 'Enter' || e.key === ' ') {
            ref.current?.click();
          }
        }}
        onDragOver={(e) => {
          e.preventDefault();
          setDrag(true);
        }}
        onDragLeave={() => setDrag(false)}
        onDrop={(e) => {
          e.preventDefault();
          setDrag(false);
          onFiles(e.dataTransfer.files);
        }}
        className={`w-full border-2 ${drag ? 'border-blue-400 bg-blue-50/50' : 'border-dashed border-gray-300'} rounded-md p-6 text-center cursor-pointer transition-colors`}
        aria-label="File upload dropzone"
      >
        <div className="text-sm text-gray-600 dark:text-gray-300">Drag & drop a .zip / .tar.gz file here, or</div>
        <button
          onClick={() => ref.current?.click()}
          className="mt-3 px-4 py-2 bg-white dark:bg-[#0b1220] border rounded-md"
          type="button"
        >
          Select files
        </button>
        <input
          ref={ref}
          className="hidden"
          type="file"
          accept={accept}
          multiple={multiple}
          onChange={(e) => onSelectFiles(e.target.files)}
        />
      </div>
    </div>
  );
};
