import React from 'react';
import type { ProjectSummary } from '../../../types/autodoc';

interface Props {
  projects: ProjectSummary[] | null;
  loading: boolean;
}

export const GenerationStats: React.FC<Props> = ({ projects, loading }) => {
  // For now, mock derived stats. In real app derive from generation history API.
  const totalReadmes = projects ? projects.length * 3 : 0;
  const successRate = 0.92; // mock
  const popular = ['Installation', 'Usage', 'API'];

  if (loading) {
    return (
      <div className="p-4 bg-white dark:bg-[#0f172a] border border-gray-100 dark:border-[#1e293b] rounded-lg shadow-sm animate-pulse">
        <div className="h-6 bg-gray-200 dark:bg-[#111827] rounded w-1/3 mb-4" />
        <div className="h-4 bg-gray-200 dark:bg-[#111827] rounded w-1/4 mb-2" />
        <div className="h-4 bg-gray-200 dark:bg-[#111827] rounded w-3/4" />
      </div>
    );
  }

  return (
    <div className="p-4 bg-white dark:bg-[#0f172a] border border-gray-100 dark:border-[#1e293b] rounded-lg shadow-sm">
      <h3 className="text-lg font-semibold">Generation Statistics</h3>
      <div className="mt-4 grid grid-cols-1 sm:grid-cols-3 gap-4">
        <div className="p-3 bg-gray-50 dark:bg-[#0b1220] rounded">
          <div className="text-sm text-gray-500">Total READMEs</div>
          <div className="text-2xl font-bold">{totalReadmes}</div>
        </div>
        <div className="p-3 bg-gray-50 dark:bg-[#0b1220] rounded">
          <div className="text-sm text-gray-500">Success Rate</div>
          <div className="text-2xl font-bold">{Math.round(successRate * 100)}%</div>
        </div>
        <div className="p-3 bg-gray-50 dark:bg-[#0b1220] rounded">
          <div className="text-sm text-gray-500">Popular Sections</div>
          <div className="mt-1 flex flex-wrap gap-2">
            {popular.map((p) => (
              <span key={p} className="text-xs px-2 py-1 bg-white dark:bg-[#071022] border rounded text-gray-700 dark:text-gray-200">
                {p}
              </span>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
};
