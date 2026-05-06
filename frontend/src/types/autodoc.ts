export type ThemeMode = 'light' | 'dark' | 'system';

export type ProjectSourceType = 'local' | 'git' | 'zip' | 'manual';

export type GenerationStatus = 'idle' | 'queued' | 'processing' | 'completed' | 'failed';

export interface AppUser {
  id: string;
  name: string;
  email: string;
  avatarUrl?: string | null;
  role?: 'admin' | 'editor' | 'viewer';
}

export interface ProjectSummary {
  id: string;
  name: string;
  description?: string | null;
  sourceType: ProjectSourceType;
  repositoryUrl?: string | null;
  language?: string | null;
  updatedAt: string;
}

export interface ProjectDetail extends ProjectSummary {
  createdAt: string;
  fileCount: number;
  branchName?: string | null;
  tags: string[];
}

export interface ReadmeDocument {
  id: string;
  projectId: string;
  title: string;
  markdown: string;
  version: number;
  status: GenerationStatus;
  createdAt: string;
  updatedAt: string;
}

export interface GenerationRequest {
  projectId: string;
  sourceType: ProjectSourceType;
  templateId?: string;
  tone?: 'professional' | 'friendly' | 'technical';
  includeSections: string[];
}

export interface GenerationHistoryItem {
  id: string;
  projectId: string;
  readmeId?: string | null;
  status: GenerationStatus;
  startedAt: string;
  completedAt?: string | null;
  errorMessage?: string | null;
}

export interface PaginationMeta {
  page: number;
  pageSize: number;
  totalItems: number;
  totalPages: number;
}

export interface ApiErrorPayload {
  status: number;
  code: string;
  message: string;
  correlationId?: string;
  fieldErrors?: Array<{
    field: string;
    message: string;
  }>;
}

export interface NavigationItem {
  label: string;
  path: string;
  icon?: string;
  exact?: boolean;
}

export interface ApiEnvelope<T> {
  data: T;
  message?: string;
  correlationId?: string;
}

export interface ApiPageResponse<T> {
  items: T[];
  meta: PaginationMeta;
}

export interface SpringPageResponse<T> {
  content: T[];
  pageable?: {
    pageNumber: number;
    pageSize: number;
  };
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  first?: boolean;
  last?: boolean;
}

export interface BackendProjectResponse {
  id: number;
  name: string;
  repoUrl?: string | null;
  primaryLanguage?: string | null;
  fileCount?: number | null;
  createdAt: string;
  updatedAt: string;
}

export interface BackendReadmeResponse {
  id: number;
  projectId: number;
  title: string;
  markdownContent: string;
  versionNumber: number;
  updatedAt: string;
}

export interface BackendReadmeRetrieveResponse {
  id: number;
  projectId: number;
  title: string;
  markdownContent: string;
  renderedHtml?: string | null;
  versionNumber: number;
  templateName?: string | null;
  tone?: string | null;
  sections?: string[] | null;
  updatedAt: string;
  etag?: string | null;
}

export interface BackendReadmeGenerationResponse {
  readmeContent: string;
  projectId: number;
  status: string;
  tokensUsed?: number | null;
  generationTimeMs?: number | null;
  model?: string | null;
  fromCache?: boolean | null;
  generatedAt?: string | null;
  errorMessage?: string | null;
  sections?: string[] | null;
}

export interface BackendReadmeHistoryResponse {
  historyId: number;
  readmeVersion: number;
  status: string;
  model?: string | null;
  template?: string | null;
  tone?: string | null;
  generatedAt: string;
  tokensUsed?: number | null;
  generationTimeMs?: number | null;
  errorMessage?: string | null;
}

export interface BackendReadmeGenerateRequest {
  projectId: number;
  template: string;
  tone?: string | null;
  includeBadges?: boolean | null;
}

export interface BackendReadmeUpdateRequest {
  markdownContent: string;
  etag?: string | null;
  changeDescription?: string | null;
  skipHtmlGeneration?: boolean;
}

export interface BackendReadmeDownloadRequest {
  format: 'md' | 'html' | 'pdf';
  includeToc?: boolean;
  includeMetadata?: boolean;
}

export interface ApiRequestOptions {
  retry?: number;
  retryDelayMs?: number;
}

export interface NormalizedApiError {
  status: number;
  code: string;
  message: string;
  correlationId?: string;
  fieldErrors?: Array<{
    field: string;
    message: string;
  }>;
  isNetworkError?: boolean;
  retryable?: boolean;
}

export interface TemplateDocument {
  id: string;
  templateKey: string;
  name: string;
  description?: string | null;
  builtIn: boolean;
  versionNumber: number;
  defaultTone?: string | null;
  sections: string[];
  templateMarkdown: string;
  ownerId?: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface BackendTemplateResponse {
  id: number;
  templateKey: string;
  name: string;
  description?: string | null;
  builtIn: boolean;
  versionNumber: number;
  defaultTone?: string | null;
  sections: string[];
  templateMarkdown: string;
  ownerId?: number | null;
  createdAt: string;
  updatedAt: string;
}

export interface BackendTemplateCreateRequest {
  templateKey: string;
  name: string;
  description?: string | null;
  defaultTone?: string | null;
  sections?: string[];
  templateMarkdown: string;
}

export interface BackendTemplateUpdateRequest {
  name: string;
  description?: string | null;
  defaultTone?: string | null;
  sections?: string[];
  templateMarkdown: string;
}

export interface BackendTemplatePreviewRequest {
  templateId: number;
  projectName?: string | null;
  projectDescription?: string | null;
  language?: string | null;
  tone?: string | null;
  includedSections?: string[];
}

export interface BackendTemplatePreviewResponse {
  templateId: number;
  previewMarkdown: string;
  tone?: string | null;
  sections: string[];
}
