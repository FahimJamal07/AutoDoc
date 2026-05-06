import { useMutation } from '@tanstack/react-query';
import type { ReadmeDocument } from '../types/autodoc';
import { emitToast } from '../lib/notifications/toast';
import { saveReadme, type SaveReadmeVariables } from '../lib/api/readme';
import { getFriendlyApiErrorMessage, notifyApiError } from '../lib/api/client';
import { queryClient, readmeQueryKeys, projectQueryKeys } from '../lib/api/query-client';

export function useSaveREADME() {
  const mutation = useMutation<ReadmeDocument, Error, SaveReadmeVariables>({
    mutationFn: saveReadme,
    onMutate: async (variables) => {
      const readmeKey = readmeQueryKeys.detail(variables.readmeId);
      await queryClient.cancelQueries({ queryKey: readmeKey });

      const previous = queryClient.getQueryData<ReadmeDocument>(readmeKey);
      const optimistic: ReadmeDocument | undefined = previous
        ? {
            ...previous,
            title: variables.title ?? previous.title,
            markdown: variables.markdownContent,
            updatedAt: new Date().toISOString(),
            version: previous.version + 1,
          }
        : undefined;

      if (optimistic) {
        queryClient.setQueryData(readmeKey, optimistic);
        queryClient.setQueryData(readmeQueryKeys.currentByProject(variables.projectId ?? previous?.projectId ?? variables.readmeId), optimistic);
      }

      return { previous };
    },
    onError: (error, variables, context) => {
      const readmeKey = readmeQueryKeys.detail(variables.readmeId);
      if (context?.previous) {
        queryClient.setQueryData(readmeKey, context.previous);
        queryClient.setQueryData(readmeQueryKeys.currentByProject(context.previous.projectId), context.previous);
      }

      notifyApiError(error, 'Failed to save README');
    },
    onSuccess: async (readme, variables) => {
      const readmeKey = readmeQueryKeys.detail(variables.readmeId);
      queryClient.setQueryData(readmeKey, readme);
      queryClient.setQueryData(readmeQueryKeys.currentByProject(readme.projectId), readme);

      await queryClient.invalidateQueries({ queryKey: readmeKey });
      await queryClient.invalidateQueries({ queryKey: readmeQueryKeys.currentByProject(readme.projectId) });
      await queryClient.invalidateQueries({ queryKey: projectQueryKeys.detail(readme.projectId) });

      emitToast({
        title: 'README saved',
        description: 'Your changes were saved successfully.',
        variant: 'success',
      });
    },
  });

  return {
    save: mutation.mutateAsync,
    saveAsync: mutation.mutateAsync,
    loading: mutation.isPending ?? mutation.isLoading ?? false,
    error: mutation.error ? new Error(getFriendlyApiErrorMessage(mutation.error)) : null,
    rawError: mutation.error ?? null,
    reset: mutation.reset,
    data: mutation.data ?? null,
  } as const;
}
