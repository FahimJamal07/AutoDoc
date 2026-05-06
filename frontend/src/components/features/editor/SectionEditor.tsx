import React, { useEffect, useRef } from 'react';
import { Controlled as CodeMirror } from '@uiw/react-codemirror';
import { githubDark, githubLight } from '@uiw/codemirror-theme-github';
import type { ReadmeSection } from '../../../types/editor';
import { useEditorStore } from '../../../store/editor-store';

interface Props {
  sectionId: string | null;
}

export const SectionEditor: React.FC<Props> = ({ sectionId }) => {
  const section = useEditorStore((s) => s.doc?.sections.find((x) => x.id === sectionId) ?? null);
  const update = useEditorStore((s) => s.updateSection);
  const editorRef = useRef<any>(null);

  useEffect(() => {
    // focus logic could go here
  }, [sectionId]);

  if (!section) return <div className="p-4 text-sm text-gray-500">Select a section to edit</div>;

  return (
    <div className="bg-white dark:bg-[#071022] border border-gray-100 dark:border-[#1e293b] rounded p-2">
      <input
        value={section.title}
        onChange={(e) => update(section.id, { title: e.target.value })}
        className="w-full mb-2 px-2 py-1 border rounded bg-gray-50 dark:bg-[#0b1220]"
      />

      <div className="h-96">
        <CodeMirror
          value={section.content}
          onChange={(value) => update(section.id, { content: value })}
          height="100%"
          theme={document.documentElement.classList.contains('dark') ? githubDark : githubLight}
          extensions={[]}
          ref={editorRef}
        />
      </div>
    </div>
  );
};
