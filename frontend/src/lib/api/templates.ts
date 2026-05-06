import type {
  BackendTemplateCreateRequest,
  BackendTemplatePreviewRequest,
  BackendTemplatePreviewResponse,
  BackendTemplateResponse,
  BackendTemplateUpdateRequest,
  TemplateDocument,
} from '../../types/autodoc';
import { apiRequest } from './client';

export function templateFromApi(input: BackendTemplateResponse): TemplateDocument {
  return {
    id: String(input.id),
    templateKey: input.templateKey,
    name: input.name,
    description: input.description ?? null,
    builtIn: input.builtIn,
    versionNumber: input.versionNumber,
    defaultTone: input.defaultTone ?? null,
    sections: input.sections ?? [],
    templateMarkdown: input.templateMarkdown,
    ownerId: input.ownerId != null ? String(input.ownerId) : null,
    createdAt: input.createdAt,
    updatedAt: input.updatedAt,
  };
}

export async function fetchTemplates(): Promise<TemplateDocument[]> {
  const response = await apiRequest<BackendTemplateResponse[]>({
    url: '/templates',
    method: 'GET',
  });
  return response.map(templateFromApi);
}

export async function fetchTemplateById(id: string | number): Promise<TemplateDocument> {
  const response = await apiRequest<BackendTemplateResponse>({
    url: `/templates/${id}`,
    method: 'GET',
  });
  return templateFromApi(response);
}

export async function fetchTemplateVersions(id: string | number): Promise<TemplateDocument[]> {
  const response = await apiRequest<BackendTemplateResponse[]>({
    url: `/templates/${id}/versions`,
    method: 'GET',
  });
  return response.map(templateFromApi);
}

export async function createTemplate(payload: BackendTemplateCreateRequest): Promise<TemplateDocument> {
  const response = await apiRequest<BackendTemplateResponse>({
    url: '/templates',
    method: 'POST',
    data: payload,
  });
  return templateFromApi(response);
}

export async function createTemplateVersion(
  id: string | number,
  payload: BackendTemplateUpdateRequest,
): Promise<TemplateDocument> {
  const response = await apiRequest<BackendTemplateResponse>({
    url: `/templates/${id}`,
    method: 'PUT',
    data: payload,
  });
  return templateFromApi(response);
}

export async function previewTemplate(
  payload: BackendTemplatePreviewRequest,
): Promise<BackendTemplatePreviewResponse> {
  return apiRequest<BackendTemplatePreviewResponse>({
    url: '/templates/preview',
    method: 'POST',
    data: payload,
  });
}
