# Auto-Doc: UI/Design System & Implementation Guide

## 🎨 Design Philosophy

**Auto-Doc** follows a modern, minimalist design philosophy focused on:
- **Clarity**: Clear information hierarchy
- **Efficiency**: Fast, intuitive workflows
- **Accessibility**: WCAG 2.1 AA compliant
- **Delight**: Smooth animations and micro-interactions
- **Consistency**: Design tokens and pattern libraries

---

## 🎭 Color Palette

### Primary Colors
```
Primary Blue: #2563eb
  - Buttons, links, primary actions
  - Light variant: #3b82f6 (hover state)
  - Dark variant: #1d4ed8 (active state)

Secondary Green: #10b981
  - Success states, positive actions
  - Light variant: #34d399 (hover state)
  - Dark variant: #059669 (active state)

Accent Amber: #f59e0b
  - Warnings, highlights, secondary CTAs
  - Light variant: #fbbf24
  - Dark variant: #d97706
```

### Semantic Colors
```
Error Red: #ef4444
Success Green: #22c55e
Warning Amber: #f59e0b
Info Blue: #3b82f6

Background Light: #ffffff
Background Gray: #f9fafb (light gray bg)
Surface: #f3f4f6 (card/panel bg)

Text Primary: #111827 (dark text)
Text Secondary: #6b7280 (gray text)
Text Tertiary: #9ca3af (light gray text)

Dark Mode Colors:
Background: #0f172a
Surface: #1e293b
Text Primary: #f1f5f9
Text Secondary: #cbd5e1
```

### Gradients
```
Primary Gradient: linear-gradient(135deg, #2563eb, #7c3aed)
Success Gradient: linear-gradient(135deg, #10b981, #06b6d4)
Warm Gradient: linear-gradient(135deg, #f59e0b, #ef4444)
```

---

## 📐 Typography System

### Font Stack
```css
Font Family: 
  - Headings: 'Inter', -apple-system, BlinkMacSystemFont, sans-serif
  - Body: 'Inter', -apple-system, BlinkMacSystemFont, sans-serif
  - Code: 'JetBrains Mono', 'Monaco', monospace
```

### Scale
```
h1: 2.5rem (40px) - Bold (700)
h2: 2rem (32px) - Bold (700)
h3: 1.5rem (24px) - Semi-bold (600)
h4: 1.25rem (20px) - Semi-bold (600)

Body Large: 1.125rem (18px) - Regular (400)
Body Regular: 1rem (16px) - Regular (400)
Body Small: 0.875rem (14px) - Regular (400)

Caption: 0.75rem (12px) - Regular (400)
Code: 0.875rem (14px) - Regular (400) - Monospace
```

### Line Heights
```
Headings: 1.2
Body: 1.6
Code: 1.5
```

---

## 🎯 Spacing System

Based on 8px base unit:

```
xs: 4px
sm: 8px
md: 16px
lg: 24px
xl: 32px
2xl: 48px
3xl: 64px
4xl: 96px

Usage:
- Padding: sm (8px), md (16px), lg (24px)
- Margin: md (16px), lg (24px), xl (32px)
- Gap: sm (8px), md (16px), lg (24px)
```

---

## 🖱️ Component Guidelines

### Buttons

**Primary Button** (Main CTA)
```
Background: #2563eb
Text: White
Padding: 12px 24px (sm), 14px 32px (md), 16px 40px (lg)
Border Radius: 8px
Font Weight: 600
Hover: #1d4ed8, shadow-md
Active: #1e40af, no shadow
Disabled: #9ca3af, cursor not-allowed

Usage: Primary actions (Generate, Save, Submit)
```

**Secondary Button** (Secondary CTA)
```
Background: #f3f4f6
Text: #111827
Padding: 12px 24px
Border: 1px #e5e7eb
Hover: #e5e7eb background
Active: #d1d5db background

Usage: Cancel, Back, Secondary actions
```

**Ghost Button** (Tertiary, Links)
```
Background: transparent
Text: #2563eb
Padding: 8px 12px
No border
Hover: Background #eff6ff
Active: Background #dbeafe

Usage: Links, optional actions
```

**Icon Button**
```
Size: 40px × 40px (standard)
Border Radius: 8px
Hover: Background #f3f4f6
Active: Background #e5e7eb

Usage: Menu, close, expand
```

### Input Fields

**Text Input / Textarea**
```
Padding: 10px 12px
Border: 1px #e5e7eb
Border Radius: 8px
Font Size: 14px
Focus: Border #2563eb, shadow-sm (blue outline)
Error: Border #ef4444, error text below
Disabled: Background #f9fafb, cursor not-allowed

Spacing:
- Label to input: 8px
- Input to helper text: 4px
```

**Select Dropdown**
```
Same as text input
Icon: Chevron down (right side, padding 12px)
Focus state: Blue border
Hover state: Light gray background
```

### Cards

**Standard Card**
```
Background: #ffffff
Border: 1px #e5e7eb
Border Radius: 12px
Padding: 24px
Shadow: 0 1px 3px rgba(0,0,0,0.1)
Hover: Shadow elevation (0 10px 15px rgba(0,0,0,0.1))
Transition: All 0.2s ease

Usage: Project cards, README blocks
```

**Floating Card (Project Thumbnail)**
```
Similar to standard card
Height: 200px (with image)
Overflow: hidden
Image: 100% cover at top
Content: 100px at bottom with gradient overlay
```

### Navigation

**Sidebar Navigation**
```
Width: 280px (expanded), 80px (collapsed)
Background: #ffffff
Border Right: 1px #e5e7eb
Menu Item Height: 44px
Icon: 20px × 20px
Text: Body Small (14px)
Active: Background #eff6ff, text #2563eb, left border 3px #2563eb
Hover: Background #f9fafb

Spacing: 8px horizontal, 4px vertical
```

**Top Navigation Bar**
```
Height: 64px
Background: #ffffff
Border Bottom: 1px #e5e7eb
Items: Centered vertically
Padding: 0 24px

Right section (User Menu, Dark mode toggle)
```

### Form States

**Default**: Regular appearance
**Hover**: Light background change, slightly elevated
**Focus**: Blue outline (2px), shadow-sm
**Disabled**: Grayed out, no cursor change on hover
**Error**: Red border, error icon, error message below
**Success**: Green border, success icon, success message
**Loading**: Spinner/skeleton, disabled state

---

## 🎬 Animation & Motion

### Transitions
```
Fast: 150ms - Quick feedback, hover states
Standard: 200ms - General UI changes
Slow: 300ms - Page transitions, complex animations
```

### Easing Functions
```
ease-in: cubic-bezier(0.4, 0, 1, 1) - Decelerate entering
ease-out: cubic-bezier(0, 0, 0.2, 1) - Decelerate leaving
ease-in-out: cubic-bezier(0.4, 0, 0.2, 1) - Smooth both
```

### Common Animations

**Button Hover**
```css
transition: all 0.2s ease-out;
transform: translateY(-2px);
box-shadow: elevation increase;
```

**Page Transition**
```css
opacity: 0 → 1 (200ms ease-out)
transform: translateY(10px) → translateY(0)
```

**Loading Spinner**
```css
animation: spin 1s linear infinite;
```

**Toast Notification**
```css
Slide in from right: translateX(400px) → 0 (200ms ease-out)
Auto-dismiss: 4000ms
Fade out: opacity 1 → 0 (200ms ease-in)
```

---

## 📱 Responsive Breakpoints

```
Mobile: < 640px
Tablet: 640px - 1024px
Desktop: > 1024px

TailwindCSS Breakpoints:
sm: 640px
md: 768px
lg: 1024px
xl: 1280px
2xl: 1536px
```

### Responsive Behavior

**Dashboard**
- Mobile: Single column layout, stacked cards
- Tablet: Two column grid
- Desktop: Three column grid with sidebar

**Editor**
- Mobile: Stacked editor/preview (toggle between)
- Tablet: Side-by-side, adjustable widths
- Desktop: Full side-by-side with sidebar

---

## ♿ Accessibility Guidelines

### WCAG 2.1 AA Compliance

**Color Contrast**
```
Normal text: 4.5:1 minimum
Large text: 3:1 minimum
UI components: 3:1 minimum

Test: Use WebAIM contrast checker
```

**Keyboard Navigation**
```
- Tab order follows visual flow
- Focus visible with 2px outline
- Skip links for main content
- Keyboard shortcuts documented
```

**Screen Reader Support**
```
- Semantic HTML (buttons, links, forms)
- ARIA labels for icon-only buttons
- Role attributes where needed
- Form labels always associated with inputs
```

**Motion**
```
- Respect prefers-reduced-motion setting
- Disable animations if user prefers reduced motion
- No flashing/strobing effects
```

### Implementation (React)

```jsx
// Accessibility attributes
<button 
  aria-label="Generate README"
  aria-describedby="gen-help"
  role="button"
  onKeyDown={(e) => e.key === 'Enter' && handleClick()}
>
  Generate
</button>

// Form labels
<label htmlFor="project-name">Project Name</label>
<input id="project-name" type="text" />

// Skip link
<a href="#main-content" className="sr-only">
  Skip to main content
</a>

// Reduced motion
@media (prefers-reduced-motion: reduce) {
  * {
    animation: none !important;
    transition: none !important;
  }
}
```

---

## 🎨 Design Implementation with TailwindCSS

### Setup
```
npm install -D tailwindcss postcss autoprefixer
npx tailwindcss init -p
```

### Custom Configuration
```js
// tailwind.config.js
module.exports = {
  theme: {
    extend: {
      colors: {
        'primary': '#2563eb',
        'secondary': '#10b981',
        'accent': '#f59e0b',
      },
      spacing: {
        'xs': '4px',
        'sm': '8px',
        'md': '16px',
        'lg': '24px',
        'xl': '32px',
      },
      fontSize: {
        'h1': ['2.5rem', { lineHeight: '1.2' }],
        'h2': ['2rem', { lineHeight: '1.2' }],
        'body': ['1rem', { lineHeight: '1.6' }],
      },
      borderRadius: {
        'sm': '6px',
        'md': '8px',
        'lg': '12px',
      },
    },
  },
}
```

### Example Component Styling

```jsx
// Primary Button
<button className="
  px-6 py-3 
  bg-primary-500 text-white 
  rounded-md font-semibold 
  hover:bg-primary-600 
  transition-colors duration-200
  focus:outline-none focus:ring-2 focus:ring-primary-500 focus:ring-offset-2
  disabled:bg-gray-300 disabled:cursor-not-allowed
">
  Generate README
</button>

// Form Input
<input 
  className="
    w-full px-3 py-2
    border border-gray-300 rounded-md
    focus:border-primary-500 focus:ring-1 focus:ring-primary-500
    disabled:bg-gray-50 disabled:cursor-not-allowed
  "
  type="text"
/>

// Card
<div className="
  bg-white rounded-lg border border-gray-200
  p-6 shadow-sm
  hover:shadow-md transition-shadow duration-200
">
  Card content
</div>
```

---

## 📦 Component Library Recommendation: shadcn/ui

### Setup
```bash
npx shadcn-ui@latest init
npm install @radix-ui/react-dialog
npm install @radix-ui/react-dropdown-menu
```

### Components to Use
```
✓ Dialog (modals)
✓ DropdownMenu (menu)
✓ Input (form inputs)
✓ Button (all button variants)
✓ Card (card layout)
✓ Tabs (section navigation)
✓ Badge (status indicators)
✓ Toast/Toaster (notifications)
✓ Progress (progress indicators)
✓ Select (dropdown selects)
```

---

## 🌓 Dark Mode Implementation

### TailwindCSS Dark Mode
```jsx
// In tailwind.config.js
module.exports = {
  darkMode: 'class',
  // ... rest of config
}

// Usage in components
<div className="bg-white dark:bg-slate-900 text-gray-900 dark:text-white">
  Content adapts to dark mode
</div>
```

### Theme Toggle
```jsx
// useTheme hook
const [theme, setTheme] = useState<'light' | 'dark'>('light');

const toggleTheme = () => {
  const newTheme = theme === 'light' ? 'dark' : 'light';
  setTheme(newTheme);
  document.documentElement.classList.toggle('dark');
  localStorage.setItem('theme', newTheme);
};
```

---

## 📊 Icon System

**Use Lucide React for icons**

```bash
npm install lucide-react
```

```jsx
import { Upload, Download, Settings, Save } from 'lucide-react';

// Usage
<Upload className="w-5 h-5" />
<Download className="w-5 h-5" />
```

### Icon Guidelines
- Size: 16px (small), 20px (regular), 24px (large)
- Color: Inherit from text color or primary color
- Consistency: Use same icon set throughout

---

## 🎯 Page Layout Templates

### Dashboard Layout
```
┌─────────────────────────────────────────┐
│  Logo  │  Search  │  Help  │  Profile  │
├─────────────────────────────────────────┤
│  ┌──────────────────────────────────┐  │
│  │ Sidebar   │  Dashboard Content   │  │
│  │           │                      │  │
│  │ - Projects│  Recent Projects     │  │
│  │ - Docs    │  [Cards Grid]        │  │
│  │ - Settings│                      │  │
│  └──────────────────────────────────┘  │
└─────────────────────────────────────────┘
```

### Editor Layout
```
┌──────────────────────────────────────────┐
│ Project: My App  │  Save  │  Export     │
├──────────────────────────────────────────┤
│ Sections│                               │
│ --------|  Editor     │  Preview       │
│ Overview│             │                 │
│ Install │  [Content]  │  [Rendered]    │
│ Usage   │             │                 │
│ License │             │                 │
│         │             │                 │
└──────────────────────────────────────────┘
```

---

## 🔍 Quality Checklist

Before launching, verify:

- [ ] Color contrast meets WCAG AA
- [ ] All interactive elements keyboard accessible
- [ ] Responsive on mobile, tablet, desktop
- [ ] Dark mode works and looks good
- [ ] All animations smooth and purposeful
- [ ] Load times < 2 seconds
- [ ] Images optimized
- [ ] No console errors
- [ ] Screen reader friendly
- [ ] Performance: Lighthouse 90+

---

## 🛠️ Tools & Resources

### Design Tools
- Figma: Design mockups
- Storybook: Component documentation
- Chromatic: Visual regression testing

### Browser Extensions
- WebAIM Contrast Checker
- axe DevTools
- Lighthouse
- React Developer Tools

### Resources
- TailwindCSS Docs: https://tailwindcss.com
- shadcn/ui: https://ui.shadcn.com
- Lucide Icons: https://lucide.dev
- WebAIM: https://webaim.org
- A11y Project: https://www.a11yproject.com

---

*This design system ensures Auto-Doc has a professional, modern, and accessible user interface.*
