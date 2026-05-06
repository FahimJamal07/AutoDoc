import React from 'react';

export const ProjectCardSkeleton: React.FC = () => {
  return (
    <div className="animate-pulse bg-white dark:bg-[#0f172a] border border-gray-100 dark:border-[#1e293b] rounded-lg overflow-hidden">
      <div className="h-36 bg-gray-200 dark:bg-[#111827]" />
      <div className="p-4">
        <div className="h-4 bg-gray-200 dark:bg-[#111827] rounded w-3/4 mb-2" />
        <div className="h-3 bg-gray-200 dark:bg-[#111827] rounded w-1/2 mb-4" />
        <div className="flex gap-2">
          <div className="h-8 w-16 bg-gray-200 dark:bg-[#111827] rounded" />
          <div className="h-8 w-16 bg-gray-200 dark:bg-[#111827] rounded" />
          <div className="h-8 w-16 bg-gray-200 dark:bg-[#111827] rounded" />
        </div>
      </div>
    </div>
  );
};
