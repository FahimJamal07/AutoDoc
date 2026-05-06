import { useMutation } from '@tanstack/react-query';
import type { ReadmeDocument } from '../types/autodoc';
import { emitToast } from '../lib/notifications/toast';
import { generateReadme, type GenerateReadmeVariables } from '../lib/api/readme';
import { getFriendlyApiErrorMessage, notifyApiError } from '../lib/api/client';
import { queryClient, readmeQueryKeys, projectQueryKeys } from '../lib/api/query-client';

export function useGenerateREADME() {
  const mutation = useMutation<ReadmeDocument, Error, GenerateReadmeVariables>({
    mutationFn: generateReadme,
    onMutate: async (variables) => {
      await queryClient.cancelQueries({ queryKey: readmeQueryKeys.currentByProject(variables.projectId) });

      const previous = queryClient.getQueryData<ReadmeDocument>(readmeQueryKeys.currentByProject(variables.projectId));

      queryClient.setQueryData<ReadmeDocument | null>(readmeQueryKeys.currentByProject(variables.projectId), (current) =>
        current
          ? {
              ...current,
              status: 'processing',
            }
          : current,
      );

      return { previous };
    },
    onError: (error, variables, context) => {
      if (context?.previous) {
        queryClient.setQueryData(readmeQueryKeys.currentByProject(variables.projectId), context.previous);
      }

      notifyApiError(error, 'Failed to generate README');
    },
    onSuccess: async (readme, variables) => {
      queryClient.setQueryData(readmeQueryKeys.currentByProject(variables.projectId), readme);
      await queryClient.invalidateQueries({ queryKey: readmeQueryKeys.currentByProject(variables.projectId) });
      await queryClient.invalidateQueries({ queryKey: projectQueryKeys.detail(variables.projectId) });
      await queryClient.invalidateQueries({ queryKey: projectQueryKeys.list() });

      emitToast({
        title: 'README generated',
        description: 'The latest README content is ready.',
        variant: 'success',
      });
    },
  });

  return {
    generate: mutation.mutateAsync,
    generateAsync: mutation.mutateAsync,
    loading: mutation.isPending ?? mutation.isLoading ?? false,
    error: mutation.error ? new Error(getFriendlyApiErrorMessage(mutation.error)) : null,
    rawError: mutation.error ?? null,
    reset: mutation.reset,
    data: mutation.data ?? null,
  } as const;
}
