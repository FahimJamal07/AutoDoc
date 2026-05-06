import create from 'zustand'
import { devtools, persist } from 'zustand/middleware'

export type Theme = 'light' | 'dark'

export type Toast = {
  id: string
  type?: 'info' | 'success' | 'error' | 'warning'
  title?: string
  message: string
  durationMs?: number
}

export interface UIState {
  theme: Theme
  sidebarCollapsed: boolean
  modals: Record<string, boolean>
  toasts: Toast[]

  setTheme: (t: Theme) => void
  toggleTheme: () => void
  setSidebarCollapsed: (v: boolean) => void
  toggleSidebar: () => void
  showModal: (key: string) => void
  hideModal: (key: string) => void

  addToast: (toast: Omit<Toast, 'id'>) => string
  removeToast: (id: string) => void
  clearToasts: () => void
}

const makeId = () => `${Date.now().toString(36)}-${Math.random().toString(36).slice(2,9)}`

export const useUIStore = create<UIState>()(
  devtools(
    persist(
      (set, get) => ({
        theme: 'light',
        sidebarCollapsed: false,
        modals: {},
        toasts: [],

        setTheme: (t) => set({ theme: t }),
        toggleTheme: () => set((s) => ({ theme: s.theme === 'light' ? 'dark' : 'light' })),

        setSidebarCollapsed: (v) => set({ sidebarCollapsed: v }),
        toggleSidebar: () => set((s) => ({ sidebarCollapsed: !s.sidebarCollapsed })),

        showModal: (key) => set((s) => ({ modals: { ...s.modals, [key]: true } })),
        hideModal: (key) => set((s) => ({ modals: { ...s.modals, [key]: false } })),

        addToast: (t) => {
          const id = makeId()
          const toast: Toast = { id, ...t }
          set((s) => ({ toasts: [...s.toasts, toast] }))
          if (toast.durationMs && toast.durationMs > 0) {
            setTimeout(() => get().removeToast(id), toast.durationMs)
          }
          return id
        },

        removeToast: (id) => set((s) => ({ toasts: s.toasts.filter((x) => x.id !== id) })),
        clearToasts: () => set({ toasts: [] }),
      }),
      {
        name: 'autodoc-ui',
        partialize: (state) => ({ theme: state.theme, sidebarCollapsed: state.sidebarCollapsed }),
      }
    ),
    { name: 'UIStore' }
  )
)

export default useUIStore
