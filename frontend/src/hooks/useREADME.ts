import { useEffect } from 'react';
import { useQuery } from '@tanstack/react-query';
import type { ReadmeDocument } from '../types/autodoc';
import { fetchCurrentReadmeByProject, fetchReadme } from '../lib/api/readme';
import { getFriendlyApiErrorMessage, notifyApiError } from '../lib/api/client';
import { readmeQueryKeys } from '../lib/api/query-client';

export function useREADME(id?: string | number | null, options?: { byProject?: boolean }) {
  const query = useQuery<ReadmeDocument, Error>({
    queryKey: options?.byProject ? readmeQueryKeys.currentByProject(id ?? 'missing') : readmeQueryKeys.detail(id ?? 'missing'),
    queryFn: () => {
      if (id == null) {
        throw new Error('README id is required');
      }

      return options?.byProject ? fetchCurrentReadmeByProject(id) : fetchReadme(id);
    },
    enabled: id != null,
    staleTime: 15_000,
  });

  useEffect(() => {
    if (query.error) {
      notifyApiError(query.error, 'Failed to load README');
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
