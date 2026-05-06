import create from 'zustand'
import { devtools, persist } from 'zustand/middleware'

export type ProjectSummary = {
  id: string
  name: string
  description?: string
  updatedAt?: string
}

export type ProjectDetail = ProjectSummary & {
  readmeId?: string | null
}

export interface ProjectFilters {
  search?: string
  tags?: string[]
}

export interface ProjectState {
  projects: ProjectSummary[]
  currentProject: ProjectDetail | null
  selectedProjectId: string | null
  filters: ProjectFilters

  setProjects: (p: ProjectSummary[]) => void
  setCurrentProject: (p: ProjectDetail | null) => void
  selectProject: (id: string | null) => void
  setFilters: (f: Partial<ProjectFilters>) => void
  addProject: (p: ProjectSummary) => void
  removeProject: (id: string) => void
  clearProjects: () => void
}

export const useProjectStore = create<ProjectState>()(
  devtools(
    persist(
      (set) => ({
        projects: [],
        currentProject: null,
        selectedProjectId: null,
        filters: {},

        setProjects: (p) => set({ projects: p }),
        setCurrentProject: (p) => set({ currentProject: p }),
        selectProject: (id) => set({ selectedProjectId: id }),
        setFilters: (f) => set((s) => ({ filters: { ...s.filters, ...f } })),
        addProject: (p) => set((s) => ({ projects: [p, ...s.projects] })),
        removeProject: (id) => set((s) => ({ projects: s.projects.filter((x) => x.id !== id) })),
        clearProjects: () => set({ projects: [], currentProject: null, selectedProjectId: null }),
      }),
      { name: 'autodoc-projects', partialize: (s) => ({ projects: s.projects, selectedProjectId: s.selectedProjectId, filters: s.filters }) }
    ),
    { name: 'ProjectStore' }
  )
)

export default useProjectStore
