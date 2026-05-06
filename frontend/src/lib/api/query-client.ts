import { QueryClient } from '@tanstack/react-query';

export const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      staleTime: 30_000,
      gcTime: 5 * 60_000,
      refetchOnWindowFocus: false,
      retry: false,
    },
    mutations: {
      retry: false,
    },
  },
});

export const projectQueryKeys = {
  all: ['projects'] as const,
  list: () => [...projectQueryKeys.all, 'list'] as const,
  detail: (id: string | number) => [...projectQueryKeys.all, 'detail', String(id)] as const,
};

export const readmeQueryKeys = {
  all: ['readme'] as const,
  detail: (id: string | number) => [...readmeQueryKeys.all, 'detail', String(id)] as const,
  currentByProject: (projectId: string | number) => [...readmeQueryKeys.all, 'project', String(projectId), 'current'] as const,
  history: (id: string | number) => [...readmeQueryKeys.all, 'history', String(id)] as const,
};

export const templateQueryKeys = {
  all: ['templates'] as const,
  list: () => [...templateQueryKeys.all, 'list'] as const,
  detail: (id: string | number) => [...templateQueryKeys.all, 'detail', String(id)] as const,
  versions: (id: string | number) => [...templateQueryKeys.all, 'versions', String(id)] as const,
};
