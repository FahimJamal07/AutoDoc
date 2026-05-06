import React from 'react';
import type { ProjectSummary } from '../../../types/autodoc';

interface Props {
  project: ProjectSummary;
}

export const ProjectCard: React.FC<Props> = ({ project }) => {
  const lastUpdated = new Date(project.updatedAt).toLocaleString();

  return (
    <article className="bg-white dark:bg-[#0f172a] border border-gray-100 dark:border-[#1e293b] rounded-lg overflow-hidden shadow-sm hover:shadow-md transition-shadow duration-200">
      <div className="h-36 bg-gradient-to-br from-blue-500 to-violet-600 flex items-end p-4">
        <div className="text-white">
          <h4 className="text-lg font-semibold truncate">{project.name}</h4>
          <p className="text-sm opacity-90 truncate">{project.language ?? '—'}</p>
        </div>
      </div>
      <div className="p-4">
        <p className="text-sm text-gray-600 dark:text-gray-300 truncate">{project.description}</p>

        <div className="mt-3 flex items-center justify-between">
          <div className="text-xs text-gray-500 dark:text-gray-400">Last modified: {lastUpdated}</div>
          <div className="flex gap-2">
            <button className="inline-flex items-center gap-2 px-3 py-1.5 bg-white/70 dark:bg-white/5 border border-gray-200 dark:border-[#273244] rounded-md text-sm hover:bg-gray-50 transition">
              View
            </button>
            <button className="inline-flex items-center gap-2 px-3 py-1.5 bg-gray-50 dark:bg-white/3 border border-gray-200 dark:border-[#273244] rounded-md text-sm hover:bg-gray-100 transition">
              Edit
            </button>
            <button className="inline-flex items-center gap-2 px-3 py-1.5 bg-transparent border border-gray-200 dark:border-[#273244] rounded-md text-sm hover:bg-gray-50 transition">
              Download
            </button>
          </div>
        </div>
      </div>
    </article>
  );
};
