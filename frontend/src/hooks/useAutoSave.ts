import { useEffect, useRef } from 'react';
import debounce from 'lodash.debounce';
import { useEditorStore } from '../store/editor-store';

// call saveFn with doc when changes stabilize
export function useAutoSave(saveFn: (doc: any) => Promise<void>, wait = 1000) {
  const doc = useEditorStore((s) => s.doc);
  const hasUnsaved = useEditorStore((s) => s.hasUnsavedChanges);
  const setSaving = useEditorStore((s) => s.setSaving);
  const markSaved = useEditorStore((s) => s.markSaved);

  const debouncedSave = useRef(
    debounce(async (toSave: any) => {
      try {
        setSaving(true);
        await saveFn(toSave);
        markSaved();
      } catch (e) {
        // keep unsaved state; caller can show notification
        console.warn('autosave failed', e);
      } finally {
        setSaving(false);
      }
    }, wait),
  );

  useEffect(() => {
    if (hasUnsaved && doc) debouncedSave.current(doc);
  }, [hasUnsaved, doc]);

  useEffect(() => () => debouncedSave.current.cancel(), []);
}
