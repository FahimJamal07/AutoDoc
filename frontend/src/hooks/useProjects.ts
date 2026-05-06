import { useEffect } from 'react';
import { useQuery } from '@tanstack/react-query';
import type { ProjectSummary } from '../types/autodoc';
import { fetchProjects, mockProjects } from '../lib/api/projects';
import { getFriendlyApiErrorMessage, notifyApiError } from '../lib/api/client';
import { projectQueryKeys } from '../lib/api/query-client';

export function useProjects() {
  const query = useQuery<ProjectSummary[], Error>({
    queryKey: projectQueryKeys.list(),
    queryFn: fetchProjects,
    placeholderData: mockProjects,
    staleTime: 30_000,
  });

  useEffect(() => {
    if (query.error) {
      notifyApiError(query.error, 'Failed to load projects');
    }
  }, [query.error]);

  return {
    data: query.data ?? mockProjects,
    loading: query.isLoading || query.isFetching,
    error: query.error ? new Error(getFriendlyApiErrorMessage(query.error)) : null,
    isFetching: query.isFetching,
    refetch: query.refetch,
  } as const;
}

