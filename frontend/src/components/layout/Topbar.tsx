import React from 'react';
import { useAppStore } from '../../store/app-store';

export const Topbar: React.FC = () => {
  const user = {
    name: 'Fahim',
    email: 'you@example.com',
    avatarUrl: undefined,
  };

  const setThemeMode = useAppStore((s) => s.setThemeMode);

  return (
    <header className="h-16 flex items-center justify-between px-4 border-b dark:border-[#1e293b] bg-white dark:bg-[#071022]">
      <div className="flex items-center gap-4">
        <div className="text-lg font-semibold">Dashboard</div>
      </div>
      <div className="flex items-center gap-4">
        <button
          className="px-3 py-2 rounded bg-gray-50 dark:bg-white/3"
          onClick={() => setThemeMode('dark')}
          title="Toggle dark"
        >
          🌙
        </button>
        <div className="relative group">
          <button className="flex items-center gap-2 px-3 py-1 rounded bg-white dark:bg-[#0b1220] border dark:border-[#273244]">
            <div className="w-8 h-8 rounded-full bg-gray-200 flex items-center justify-center">{user.name[0]}</div>
            <div className="hidden sm:block text-left">
              <div className="text-sm font-medium">{user.name}</div>
              <div className="text-xs text-gray-500">{user.email}</div>
            </div>
          </button>
        </div>
      </div>
    </header>
  );
};
