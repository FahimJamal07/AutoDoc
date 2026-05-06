import create from 'zustand'
import { devtools } from 'zustand/middleware'

export type ReadmeDocument = {
  id: string
  projectId?: string
  content: string
  updatedAt?: string
}

export type EditHistoryEntry = {
  id: string
  timestamp: number
  content: string
}

export type GenerationStatus = 'idle' | 'generating' | 'completed' | 'failed'

export interface EditorState {
  currentReadme: ReadmeDocument | null
  editHistory: EditHistoryEntry[]
  hasUnsavedChanges: boolean
  generationStatus: GenerationStatus

  setCurrentReadme: (r: ReadmeDocument | null) => void
  updateContent: (content: string) => void
  pushHistory: (entry: Omit<EditHistoryEntry, 'id'>) => void
  undo: () => void
  markSaved: () => void
  markUnsaved: () => void
  setGenerationStatus: (s: GenerationStatus) => void
  clearHistory: () => void
}

const makeId = () => `${Date.now().toString(36)}-${Math.random().toString(36).slice(2,9)}`

export const useEditorStore = create<EditorState>()(
  devtools((set, get) => ({
    currentReadme: null,
    editHistory: [],
    hasUnsavedChanges: false,
    generationStatus: 'idle',

    setCurrentReadme: (r) => set({ currentReadme: r, editHistory: [], hasUnsavedChanges: false }),

    updateContent: (content) => {
      set((s) => ({ currentReadme: s.currentReadme ? { ...s.currentReadme, content, updatedAt: new Date().toISOString() } : null, hasUnsavedChanges: true }))
    },

    pushHistory: (entry) => set((s) => ({ editHistory: [...s.editHistory, { id: makeId(), ...entry }].slice(-50) })),

    undo: () => set((s) => {
      const history = s.editHistory
      if (history.length === 0) return {}
      const last = history[history.length - 1]
      return { currentReadme: s.currentReadme ? { ...s.currentReadme, content: last.content } : s.currentReadme, editHistory: history.slice(0, -1), hasUnsavedChanges: true }
    }),

    markSaved: () => set({ hasUnsavedChanges: false }),
    markUnsaved: () => set({ hasUnsavedChanges: true }),

    setGenerationStatus: (s) => set({ generationStatus: s }),
    clearHistory: () => set({ editHistory: [] }),
  }))
)

export default useEditorStore
import { create } from 'zustand';
import { devtools, persist } from 'zustand/middleware';
import type { ReadmeDocument, ReadmeSection } from '../types/editor';

export interface EditorState {
  doc: ReadmeDocument | null;
  isSaving: boolean;
  hasUnsavedChanges: boolean;
}

export interface EditorActions {
  setDoc: (doc: ReadmeDocument) => void;
  addSection: (section: ReadmeSection) => void;
  updateSection: (id: string, patch: Partial<ReadmeSection>) => void;
  removeSection: (id: string) => void;
  reorderSections: (from: number, to: number) => void;
  setSaving: (saving: boolean) => void;
  markSaved: () => void;
}

const initial: EditorState = {
  doc: null,
  isSaving: false,
  hasUnsavedChanges: false,
};

export const useEditorStore = create<EditorState & EditorActions>()(
  devtools(
    persist(
      (set, get) => ({
        ...initial,
        setDoc: (doc) => set({ doc, hasUnsavedChanges: false }),
        addSection: (section) =>
          set((s) => ({
            doc: s.doc ? { ...s.doc, sections: [...s.doc.sections, section] } : s.doc,
            hasUnsavedChanges: true,
          })),
        updateSection: (id, patch) =>
          set((s) => ({
            doc: s.doc
              ? { ...s.doc, sections: s.doc.sections.map((sec) => (sec.id === id ? { ...sec, ...patch } : sec)) }
              : s.doc,
            hasUnsavedChanges: true,
          })),
        removeSection: (id) =>
          set((s) => ({
            doc: s.doc ? { ...s.doc, sections: s.doc.sections.filter((sec) => sec.id !== id) } : s.doc,
            hasUnsavedChanges: true,
          })),
        reorderSections: (from, to) =>
          set((s) => {
            if (!s.doc) return {} as any;
            const arr = [...s.doc.sections];
            const [m] = arr.splice(from, 1);
            arr.splice(to, 0, m);
            return { doc: { ...s.doc, sections: arr }, hasUnsavedChanges: true } as any;
          }),
        setSaving: (saving) => set({ isSaving: saving }),
        markSaved: () => set({ hasUnsavedChanges: false }),
      }),
      { name: 'autodoc-editor' },
    ),
    { name: 'EditorStore' },
  ),
);
