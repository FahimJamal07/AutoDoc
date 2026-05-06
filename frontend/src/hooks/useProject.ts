import { useEffect } from 'react';
import { useQuery } from '@tanstack/react-query';
import type { ProjectDetail } from '../types/autodoc';
import { fetchProject } from '../lib/api/projects';
import { getFriendlyApiErrorMessage, notifyApiError } from '../lib/api/client';
import { projectQueryKeys } from '../lib/api/query-client';

export function useProject(id?: string | number | null) {
  const query = useQuery<ProjectDetail, Error>({
    queryKey: projectQueryKeys.detail(id ?? 'missing'),
    queryFn: () => {
      if (id == null) {
        throw new Error('Project id is required');
      }
      return fetchProject(id);
    },
    enabled: id != null,
    staleTime: 30_000,
  });

  useEffect(() => {
    if (query.error) {
      notifyApiError(query.error, 'Failed to load project');
    }
  }, [query.error]);

  return {
    data: query.data ?? null,
    loading: query.isLoading || query.isFetching,
    error: query.error ? new Error(getFriendlyApiErrorMessage(query.error)) : null,
    isFetching: query.isFetching,
    refetch: query.refetch,
  } as const;
}
