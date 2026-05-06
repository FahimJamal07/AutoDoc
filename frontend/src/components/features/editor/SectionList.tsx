import React from 'react';
import type { ReadmeSection } from '../../../types/editor';
import { useEditorStore } from '../../../store/editor-store';

interface Props {
  onSelect: (id: string) => void;
  selectedId?: string | null;
}

export const SectionList: React.FC<Props> = ({ onSelect, selectedId }) => {
  const sections = useEditorStore((s) => s.doc?.sections ?? []);
  const addSection = useEditorStore((s) => s.addSection);
  const removeSection = useEditorStore((s) => s.removeSection);
  const reorder = useEditorStore((s) => s.reorderSections);

  // basic drag-drop for reordering
  const onDragStart = (e: React.DragEvent, idx: number) => {
    e.dataTransfer.setData('text/plain', String(idx));
    e.dataTransfer.effectAllowed = 'move';
  };
  const onDrop = (e: React.DragEvent, idx: number) => {
    const from = Number(e.dataTransfer.getData('text/plain'));
    reorder(from, idx);
  };

  return (
    <div className="p-3 bg-white dark:bg-[#071022] border border-gray-100 dark:border-[#1e293b] rounded">
      <div className="flex items-center justify-between mb-3">
        <h4 className="text-sm font-semibold">Sections</h4>
        <button
          onClick={() =>
            addSection({ id: Math.random().toString(36).slice(2, 9), title: 'New Section', content: 'Write content...' })
          }
          className="px-2 py-1 bg-blue-600 text-white rounded text-sm"
        >
          + Add
        </button>
      </div>

      <ul className="space-y-2">
        {sections.map((s, i) => (
          <li
            key={s.id}
            draggable
            onDragStart={(e) => onDragStart(e, i)}
            onDrop={(e) => onDrop(e, i)}
            onDragOver={(e) => e.preventDefault()}
            className={`p-2 rounded cursor-pointer flex items-center justify-between ${s.id === selectedId ? 'bg-gray-100 dark:bg-[#0b1220]' : ''}`}
            onClick={() => onSelect(s.id)}
          >
            <div>
              <div className="text-sm font-medium truncate">{s.title}</div>
              <div className="text-xs text-gray-500 truncate">{s.content.slice(0, 60)}</div>
            </div>
            <div className="flex items-center gap-2">
              <button onClick={(e) => { e.stopPropagation(); removeSection(s.id); }} className="text-xs px-2 py-1 bg-gray-50 rounded">Remove</button>
            </div>
          </li>
        ))}
      </ul>
    </div>
  );
};
