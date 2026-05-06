import { create } from 'zustand';
import { devtools, persist } from 'zustand/middleware';
import type { GenerationHistoryItem, ProjectDetail, ReadmeDocument, ThemeMode } from '../types/autodoc';

export interface AppState {
  themeMode: ThemeMode;
  sidebarCollapsed: boolean;
  activeProject: ProjectDetail | null;
  activeReadme: ReadmeDocument | null;
  generationHistory: GenerationHistoryItem[];
  isGlobalLoading: boolean;
}

export interface AppActions {
  setThemeMode: (themeMode: ThemeMode) => void;
  toggleSidebar: () => void;
  setSidebarCollapsed: (collapsed: boolean) => void;
  setActiveProject: (project: ProjectDetail | null) => void;
  setActiveReadme: (readme: ReadmeDocument | null) => void;
  setGenerationHistory: (items: GenerationHistoryItem[]) => void;
  setGlobalLoading: (isLoading: boolean) => void;
  resetAppState: () => void;
}

const initialState: AppState = {
  themeMode: 'system',
  sidebarCollapsed: false,
  activeProject: null,
  activeReadme: null,
  generationHistory: [],
  isGlobalLoading: false,
};

export const useAppStore = create<AppState & AppActions>()(
  devtools(
    persist(
      (set) => ({
        ...initialState,
        setThemeMode: (themeMode) => set({ themeMode }),
        toggleSidebar: () => set((state) => ({ sidebarCollapsed: !state.sidebarCollapsed })),
        setSidebarCollapsed: (collapsed) => set({ sidebarCollapsed: collapsed }),
        setActiveProject: (project) => set({ activeProject: project }),
        setActiveReadme: (readme) => set({ activeReadme: readme }),
        setGenerationHistory: (items) => set({ generationHistory: items }),
        setGlobalLoading: (isLoading) => set({ isGlobalLoading: isLoading }),
        resetAppState: () => set(initialState),
      }),
      {
        name: 'autodoc-ui-state',
        partialize: (state) => ({
          themeMode: state.themeMode,
          sidebarCollapsed: state.sidebarCollapsed,
        }),
      },
    ),
    { name: 'AutoDocStore' },
  ),
);
