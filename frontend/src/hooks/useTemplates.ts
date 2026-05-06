import { useMutation, useQuery } from '@tanstack/react-query';
import type {
  BackendTemplateCreateRequest,
  BackendTemplatePreviewRequest,
  BackendTemplateUpdateRequest,
} from '../types/autodoc';
import {
  createTemplate,
  createTemplateVersion,
  fetchTemplateById,
  fetchTemplates,
  fetchTemplateVersions,
  previewTemplate,
} from '../lib/api/templates';
import { queryClient, templateQueryKeys } from '../lib/api/query-client';

export function useTemplates() {
  return useQuery({
    queryKey: templateQueryKeys.list(),
    queryFn: fetchTemplates,
  });
}

export function useTemplate(id: string | number | null) {
  return useQuery({
    queryKey: id ? templateQueryKeys.detail(id) : [...templateQueryKeys.all, 'detail', 'none'],
    queryFn: () => fetchTemplateById(id as string | number),
    enabled: id != null,
  });
}

export function useTemplateVersions(id: string | number | null) {
  return useQuery({
    queryKey: id ? templateQueryKeys.versions(id) : [...templateQueryKeys.all, 'versions', 'none'],
    queryFn: () => fetchTemplateVersions(id as string | number),
    enabled: id != null,
  });
}

export function useCreateTemplate() {
  return useMutation({
    mutationFn: (payload: BackendTemplateCreateRequest) => createTemplate(payload),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: templateQueryKeys.list() });
    },
  });
}

export function useCreateTemplateVersion(templateId: string | number) {
  return useMutation({
    mutationFn: (payload: BackendTemplateUpdateRequest) => createTemplateVersion(templateId, payload),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: templateQueryKeys.detail(templateId) });
      await queryClient.invalidateQueries({ queryKey: templateQueryKeys.versions(templateId) });
      await queryClient.invalidateQueries({ queryKey: templateQueryKeys.list() });
    },
  });
}

export function useTemplatePreview() {
  return useMutation({
    mutationFn: (payload: BackendTemplatePreviewRequest) => previewTemplate(payload),
  });
}
