import type {
  BackendProjectResponse,
  BackendReadmeHistoryResponse,
  ProjectDetail,
  ProjectSummary,
  GenerationHistoryItem,
  SpringPageResponse,
} from '../../types/autodoc';
import { apiRequest } from './client';
import { projectQueryKeys } from './query-client';

export const mockProjects: ProjectSummary[] = [
  {
    id: 'p1',
    name: 'AutoDoc Backend',
    description: 'Spring Boot services for README generation',
    sourceType: 'git',
    repositoryUrl: 'https://github.com/example/autodoc-backend',
    language: 'Java',
    updatedAt: new Date().toISOString(),
  },
  {
    id: 'p2',
    name: 'Frontend Playground',
    description: 'React + Vite frontend for Auto-Doc',
    sourceType: 'git',
    repositoryUrl: 'https://github.com/example/autodoc-frontend',
    language: 'TypeScript',
    updatedAt: new Date(Date.now() - 1000 * 60 * 60 * 24).toISOString(),
  },
  {
    id: 'p3',
    name: 'Example Library',
    description: 'Helper utilities and templates',
    sourceType: 'local',
    repositoryUrl: null as any,
    language: 'JavaScript',
    updatedAt: new Date(Date.now() - 1000 * 60 * 60 * 48).toISOString(),
  },
];

export function projectSummaryFromApi(project: BackendProjectResponse): ProjectSummary {
  return {
    id: String(project.id),
    name: project.name,
    description: null,
    sourceType: project.repoUrl ? 'git' : 'manual',
    repositoryUrl: project.repoUrl ?? null,
    language: project.primaryLanguage ?? null,
    updatedAt: project.updatedAt,
  };
}

export function projectDetailFromApi(project: BackendProjectResponse): ProjectDetail {
  return {
    ...projectSummaryFromApi(project),
    createdAt: project.createdAt,
    fileCount: project.fileCount ?? 0,
    branchName: null,
    tags: [],
  };
}

export function historyItemFromApi(history: BackendReadmeHistoryResponse, readmeId: string | number): GenerationHistoryItem {
  return {
    id: String(history.historyId),
    projectId: String(readmeId),
    readmeId: null,
    status: history.status.toLowerCase() as GenerationHistoryItem['status'],
    startedAt: history.generatedAt,
    completedAt: history.generatedAt,
    errorMessage: history.errorMessage ?? null,
  };
}

export async function fetchProjects(): Promise<ProjectSummary[]> {
  const response = await apiRequest<SpringPageResponse<BackendProjectResponse>>({
    url: '/projects',
    method: 'GET',
  });

  return response.content.map(projectSummaryFromApi);
}

export async function fetchProject(projectId: string | number): Promise<ProjectDetail> {
  const response = await apiRequest<BackendProjectResponse>({
    url: `/projects/${projectId}`,
    method: 'GET',
  });

  return projectDetailFromApi(response);
}

export async function fetchGenerationHistory(readmeId: string | number): Promise<GenerationHistoryItem[]> {
  const response = await apiRequest<SpringPageResponse<BackendReadmeHistoryResponse>>({
    url: `/readme/${readmeId}/history`,
    method: 'GET',
  });

  return response.content.map((history) => historyItemFromApi(history, readmeId));
}

export const projectKeys = projectQueryKeys;

