import React from 'react';
import { useEditorStore } from '../../../store/editor-store';

interface Props {
  onExport?: (format: 'md' | 'html' | 'pdf') => void;
  onShare?: () => void;
}

export const EditorToolbar: React.FC<Props> = ({ onExport, onShare }) => {
  const doc = useEditorStore((s) => s.doc);
  const isSaving = useEditorStore((s) => s.isSaving);
  const hasUnsaved = useEditorStore((s) => s.hasUnsavedChanges);

  return (
    <div className="flex items-center justify-between gap-4 p-3 border-b dark:border-[#1e293b] bg-white dark:bg-[#071022]">
      <div>
        <div className="text-lg font-semibold">{doc?.title ?? 'Untitled README'}</div>
        <div className="text-xs text-gray-500">{isSaving ? 'Saving…' : hasUnsaved ? 'Unsaved changes' : 'All changes saved'}</div>
      </div>

      <div className="flex items-center gap-2">
        <button onClick={() => onExport?.('md')} className="px-3 py-1 bg-gray-50 dark:bg-white/3 rounded">Export MD</button>
        <button onClick={() => onExport?.('html')} className="px-3 py-1 bg-gray-50 dark:bg-white/3 rounded">Export HTML</button>
        <button onClick={() => onExport?.('pdf')} className="px-3 py-1 bg-gray-50 dark:bg-white/3 rounded">Export PDF</button>
        <button onClick={onShare} className="px-3 py-1 bg-blue-600 text-white rounded">Share</button>
      </div>
    </div>
  );
};
