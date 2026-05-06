import React from 'react';
import { useState } from 'react';

export const QuickActionsBar: React.FC = () => {
  const [query, setQuery] = useState('');

  return (
    <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3">
      <div className="flex items-center gap-3">
        <button className="px-4 py-2 bg-blue-600 text-white rounded-md shadow-sm hover:bg-blue-700 transition">New Project</button>
        <label className="px-4 py-2 bg-white dark:bg-[#0b1220] border rounded-md cursor-pointer hover:bg-gray-50 transition">
          Upload Files
          <input type="file" multiple className="hidden" />
        </label>
      </div>

      <div className="flex items-center gap-2 w-full sm:w-auto">
        <input
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          placeholder="Search projects..."
          className="flex-1 sm:w-64 px-3 py-2 border rounded-md bg-white dark:bg-[#071022] border-gray-200 dark:border-[#273244]"
        />
        <button className="px-3 py-2 bg-gray-50 dark:bg-white/3 border rounded-md">Search</button>
      </div>
    </div>
  );
};
