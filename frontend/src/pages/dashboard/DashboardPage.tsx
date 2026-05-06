import React from 'react';
import { ErrorBoundary } from '../../components/shared/ErrorBoundary';
import { Sidebar } from '../../components/layout/Sidebar';
import { Topbar } from '../../components/layout/Topbar';
import { QuickActionsBar } from '../../components/features/dashboard/QuickActionsBar';
import { RecentProjects } from '../../components/features/dashboard/RecentProjects';
import { GenerationStats } from '../../components/features/dashboard/GenerationStats';
import { useProjects } from '../../hooks/useProjects';

export const DashboardPage: React.FC = () => {
  const { data: projects, loading, error } = useProjects();

  return (
    <div className="min-h-screen flex bg-gray-50 dark:bg-[#071022]">
      <Sidebar />
      <div className="flex-1 flex flex-col">
        <Topbar />
        <main className="p-4 md:p-6 lg:p-8">
          <ErrorBoundary>
            <section className="mb-6">
              <QuickActionsBar />
            </section>

            <section className="grid grid-cols-1 lg:grid-cols-3 gap-6">
              <div className="lg:col-span-2">
                <h2 className="text-xl font-semibold mb-3">Recent Projects</h2>
                <RecentProjects projects={projects} loading={loading} />
                {error ? <div className="mt-3 text-sm text-yellow-600">Showing cached data due to network error.</div> : null}
              </div>

              <aside className="lg:col-span-1">
                <GenerationStats projects={projects} loading={loading} />
              </aside>
            </section>
          </ErrorBoundary>
        </main>
      </div>
    </div>
  );
};
