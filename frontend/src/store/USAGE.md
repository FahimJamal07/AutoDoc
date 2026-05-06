# Zustand Stores — Usage Examples

This file shows short examples of subscribing to the stores created in `src/store`.

1) Read theme in a component

```tsx
import React from 'react'
import useUIStore from '@/store/ui-store'

export function ThemeToggle() {
  const theme = useUIStore((s) => s.theme)
  const toggle = useUIStore((s) => s.toggleTheme)
  return (
    <button onClick={toggle}>{theme === 'light' ? 'Switch to dark' : 'Switch to light'}</button>
  )
}
```

2) Subscribe to selected project with shallow selector

```tsx
import React from 'react'
import useProjectStore from '@/store/project-store'

export function ProjectHeader() {
  const project = useProjectStore((s) => s.currentProject)
  if (!project) return <div>No project selected</div>
  return <h1>{project.name}</h1>
}
```

3) Reacting to editor unsaved changes

```tsx
import React, { useEffect } from 'react'
import useEditorStore from '@/store/editor-store'

export function AutoSaveWatcher() {
  const hasUnsaved = useEditorStore((s) => s.hasUnsavedChanges)
  useEffect(() => {
    if (!hasUnsaved) return
    const id = setTimeout(() => {
      // trigger save, e.g. call API hook
      // saveReadme(currentReadme)
    }, 2000)
    return () => clearTimeout(id)
  }, [hasUnsaved])
  return null
}
```

4) Listening to store changes (subscribe)

```ts
import useUIStore from '@/store/ui-store'

const unsub = useUIStore.subscribe((state) => state.theme, (theme) => {
  console.log('theme changed to', theme)
})

// call unsub() to stop listening
```

Notes:
- Install dependencies: `zustand` and `zustand/middleware`.
- The stores persist only preferences (UI and Project filters/selection). Editor content is intentionally not persisted by default.
