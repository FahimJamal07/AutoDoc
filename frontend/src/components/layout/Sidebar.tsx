import React from 'react';
import { useAppStore } from '../../store/app-store';
import { Link } from 'react-router-dom';

export const Sidebar: React.FC = () => {
  const sidebarCollapsed = useAppStore((s) => s.sidebarCollapsed);
  const toggle = useAppStore((s) => s.toggleSidebar);
  const themeMode = useAppStore((s) => s.themeMode);
  const setThemeMode = useAppStore((s) => s.setThemeMode);

  return (
    <aside className={`bg-white dark:bg-[#071022] border-r dark:border-[#1e293b] ${sidebarCollapsed ? 'w-20' : 'w-72'} transition-all duration-200`}>
      <div className="p-4 flex items-center justify-between">
        <div className="font-semibold">Auto-Doc</div>
        <button onClick={toggle} className="text-sm opacity-70">{sidebarCollapsed ? '→' : '←'}</button>
      </div>

      <nav className="px-2 py-4 space-y-1">
        <Link to="/dashboard" className="block px-3 py-2 rounded hover:bg-gray-50 dark:hover:bg-[#0b1220]">Dashboard</Link>
        <Link to="/generator" className="block px-3 py-2 rounded hover:bg-gray-50 dark:hover:bg-[#0b1220]">Generator</Link>
        <Link to="/editor" className="block px-3 py-2 rounded hover:bg-gray-50 dark:hover:bg-[#0b1220]">Editor</Link>
        <Link to="/templates" className="block px-3 py-2 rounded hover:bg-gray-50 dark:hover:bg-[#0b1220]">Templates</Link>
        <Link to="/settings" className="block px-3 py-2 rounded hover:bg-gray-50 dark:hover:bg-[#0b1220]">Settings</Link>
      </nav>

      <div className="mt-auto p-4">
        <div className="flex items-center justify-between gap-2">
          <div className="text-sm">Theme</div>
          <select
            value={themeMode}
            onChange={(e) => setThemeMode(e.target.value as any)}
            className="bg-white dark:bg-[#071022] border rounded px-2 py-1 text-sm"
          >
            <option value="system">System</option>
            <option value="light">Light</option>
            <option value="dark">Dark</option>
          </select>
        </div>
      </div>
    </aside>
  );
};
