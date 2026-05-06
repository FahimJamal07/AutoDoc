import React, { useEffect, useState, useCallback } from 'react';
import { EditorToolbar } from '../../components/features/editor/EditorToolbar';
import { SectionList } from '../../components/features/editor/SectionList';
import { SectionEditor } from '../../components/features/editor/SectionEditor';
import { PreviewPane } from '../../components/features/editor/PreviewPane';
import { useEditorStore } from '../../store/editor-store';
import { useAutoSave } from '../../hooks/useAutoSave';
import { ReadmeDocument } from '../../types/editor';

export const EditorPage: React.FC = () => {
  const setDoc = useEditorStore((s) => s.setDoc);
  const doc = useEditorStore((s) => s.doc);
  const updateDoc = useEditorStore((s) => s.setDoc);
  const [selected, setSelected] = useState<string | null>(null);

  // initialize with a default doc for demo
  useEffect(() => {
    const initial: ReadmeDocument = {
      id: 'r1',
      projectId: 'p1',
      title: 'Project README',
      sections: [
        { id: 's1', title: 'Overview', content: 'Project overview...' },
        { id: 's2', title: 'Installation', content: 'Install steps...' },
      ],
    };
    setDoc(initial);
    setSelected(initial.sections[0].id);
  }, []);

  // fake save function; replace with API call
  const saveFn = useCallback(async (docToSave: ReadmeDocument) => {
    // simulate network latency
    await new Promise((res) => setTimeout(res, 400));
    // update the doc's updatedAt
    updateDoc({ ...docToSave, updatedAt: new Date().toISOString() });
  }, []);

  useAutoSave(saveFn, 1200);

  // keyboard shortcut: ctrl/cmd+S to force save
  useEffect(() => {
    const onKey = (e: KeyboardEvent) => {
      if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 's') {
        e.preventDefault();
        if (doc) saveFn(doc);
      }
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [doc, saveFn]);

  return (
    <div className="min-h-screen bg-gray-50 dark:bg-[#071022]">
      <EditorToolbar onExport={() => {}} onShare={() => {}} />
      <div className="p-4 md:p-6 lg:p-8">
        <div className="grid grid-cols-1 lg:grid-cols-4 gap-6">
          <div className="lg:col-span-1">
            <SectionList onSelect={(id) => setSelected(id)} selectedId={selected} />
          </div>

          <div className="lg:col-span-2">
            <SectionEditor sectionId={selected} />
          </div>

          <div className="lg:col-span-1">
            <PreviewPane sections={doc?.sections ?? []} />
          </div>
        </div>
      </div>
    </div>
  );
};
