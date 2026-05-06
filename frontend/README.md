# Auto-Doc Frontend Architecture

React + TypeScript + Vite frontend scaffold for Auto-Doc.

## Goals

- Modern, clean UI with a minimalist visual language
- Mobile-first responsive layout
- Dark mode support
- Component-based architecture
- TailwindCSS for styling
- shadcn/ui for reusable components
- Zustand for client state
- React Router v6 for navigation

## Recommended Folder Structure

```text
frontend/
├── public/
├── src/
│   ├── app/
│   │   ├── providers/
│   │   ├── router/
│   │   └── layout/
│   ├── components/
│   │   ├── ui/
│   │   ├── layout/
│   │   ├── shared/
│   │   └── features/
│   │       ├── dashboard/
│   │       ├── generator/
│   │       ├── editor/
│   │       └── settings/
│   ├── hooks/
│   ├── lib/
│   │   ├── api/
│   │   ├── utils/
│   │   └── constants/
│   ├── pages/
│   │   ├── dashboard/
│   │   ├── generator/
│   │   ├── editor/
│   │   └── settings/
│   ├── routes/
│   ├── store/
│   ├── styles/
│   ├── types/
│   └── main.tsx
├── index.html
├── package.json
├── tailwind.config.ts
├── tsconfig.json
└── vite.config.ts
```

## Design Token System

Use the palette and spacing from `DESIGN_SYSTEM.md` as the source of truth.

### Color tokens

- Primary: `#2563eb`
- Primary hover: `#3b82f6`
- Primary active: `#1d4ed8`
- Secondary: `#10b981`
- Accent: `#f59e0b`
- Error: `#ef4444`
- Success: `#22c55e`
- Warning: `#f59e0b`
- Info: `#3b82f6`
- Light background: `#ffffff`
- Light surface: `#f3f4f6`
- Light text primary: `#111827`
- Light text secondary: `#6b7280`
- Dark background: `#0f172a`
- Dark surface: `#1e293b`
- Dark text primary: `#f1f5f9`
- Dark text secondary: `#cbd5e1`

### Spacing tokens

Use an 8px base scale:

- `xs` = 4px
- `sm` = 8px
- `md` = 16px
- `lg` = 24px
- `xl` = 32px
- `2xl` = 48px
- `3xl` = 64px
- `4xl` = 96px

### Typography tokens

- Headings: `Inter`, `system-ui`, sans-serif
- Body: `Inter`, `system-ui`, sans-serif
- Code: `JetBrains Mono`, monospace
- H1: 40px / 700
- H2: 32px / 700
- H3: 24px / 600
- H4: 20px / 600
- Body: 16px / 400
- Small: 14px / 400
- Caption: 12px / 400

### Implementation guidance

- Keep tokens in TypeScript for runtime use.
- Mirror the same values into Tailwind theme extensions and CSS variables.
- Expose semantic tokens rather than raw hex values in components.
- Support dark mode through a class-based theme switcher.

## Custom Hook Strategy

Keep hooks focused and composable.

- `useTheme` for dark mode state and persistence
- `useDebounce` for search and live filter inputs
- `useDisclosure` for modal, drawer, and sheet toggles
- `useApi` for request lifecycle helpers when a plain fetch wrapper is not enough
- `useLocalStorage` for persisted UI preferences
- `useProjectContext` for page-level project selection when needed

Rules:

- Hooks should return typed data and typed actions.
- Keep data-fetching hooks separate from visual state hooks.
- Prefer one responsibility per hook.
- Put reusable logic in `src/hooks/` and API helpers in `src/lib/`.

## State Management Approach

Use Zustand for lightweight global state.

### Store slices

- `auth` for user session and permissions
- `projects` for selected project, project list, and loading state
- `readme` for generated README content, history, and editor status
- `ui` for sidebar state, theme mode, toasts, and dialogs

### Guidance

- Keep server data in the API cache or a query layer if added later.
- Keep client-only UI state in Zustand.
- Persist only user preferences such as theme and sidebar collapse.
- Use selectors to avoid unnecessary re-renders.

## Routing Structure

Use React Router v6 with nested layouts.

### Route map

- `/` -> redirect to `/dashboard`
- `/dashboard` -> project overview and recent activity
- `/projects/:projectId` -> project details
- `/generator` -> upload and README generation flow
- `/editor/:readmeId` -> markdown editor with preview
- `/settings` -> preferences and API settings
- `*` -> not found page

### Layout strategy

- Public routes: minimal shell for marketing or auth later
- App routes: authenticated shell with sidebar and top bar
- Nested routes: page content rendered inside the app shell

## Component Hierarchy Diagram

```mermaid
flowchart TD
  App[App] --> Providers[App Providers]
  Providers --> Router[React Router v6]
  Router --> Shell[App Shell]
  Shell --> Sidebar[Sidebar Navigation]
  Shell --> Topbar[Top Bar]
  Shell --> Outlet[Route Outlet]

  Outlet --> Dashboard[Dashboard Page]
  Outlet --> Generator[Generator Page]
  Outlet --> Editor[Editor Page]
  Outlet --> Settings[Settings Page]

  Dashboard --> ProjectList[ProjectList]
  Dashboard --> RecentActivity[RecentActivity]
  Generator --> UploadZone[UploadZone]
  Generator --> ProjectForm[ProjectForm]
  Generator --> GenerationOptions[GenerationOptions]
  Editor --> MarkdownEditor[MarkdownEditor]
  Editor --> PreviewPane[PreviewPane]
  Settings --> ThemeSettings[ThemeSettings]
  Settings --> ApiSettings[ApiSettings]

  ProjectList --> ProjectCard[ProjectCard]
  MarkdownEditor --> EditorToolbar[EditorToolbar]
  PreviewPane --> ReadmePreview[ReadmePreview]
```

## Type Safety

All shared data contracts should live in `src/types/` and be imported by:

- pages
- components
- stores
- API client functions

Keep request and response types separate when the backend payloads diverge.
