import { Repository, RepositoryUploadRequest, UploadResponse } from '../types';
import apiClient from './client';

export const connectRepository = async (repository: Repository): Promise<Repository> => {
  try {
    const response = await apiClient.post<Repository>('/search/repositories', repository);
    return response.data;
  } catch (error) {
    console.error('Failed to connect repository:', error);
    throw new Error('Failed to connect repository');
  }
};

export const connectMultipleRepositories = async (
  request: RepositoryUploadRequest
): Promise<UploadResponse> => {
  try {
    const response = await apiClient.post<UploadResponse>('/search/repositories/batch-connect', request);
    return response.data;
  } catch (error) {
    console.error('Failed to connect repositories:', error);
    throw new Error('Failed to connect multiple repositories');
  }
};

export const getRepositories = async (): Promise<Repository[]> => {
  try {
    const response = await apiClient.get<Repository[]>('/search/repositories');
    return response.data;
  } catch (error) {
    console.error('Failed to fetch repositories:', error);
    return [];
  }
};

export const disconnectRepository = async (repositoryId: string): Promise<void> => {
  try {
    await apiClient.delete(`/repositories/${repositoryId}`);
  } catch (error) {
    console.error('Failed to disconnect repository:', error);
    throw new Error('Failed to disconnect repository');
  }
};

export const syncRepository = async (repositoryId: string): Promise<Repository> => {
  try {
    const response = await apiClient.post<Repository>(`/repositories/${repositoryId}/sync`);
    return response.data;
  } catch (error) {
    console.error('Failed to sync repository:', error);
    throw new Error('Failed to sync repository');
  }
};

export const processGitHubRepository = async (url: string, language: string, clearExisting: boolean = true): Promise<UploadResponse> => {
  try {
    const response = await apiClient.post<UploadResponse>('/upload/github', { 
      url, 
      language,
      clearExisting: clearExisting.toString()
    });
    return response.data;
  } catch (error) {
    console.error('Failed to process GitHub repository:', error);
    throw new Error('Failed to process GitHub repository');
  }
};

export const clearAllData = async (): Promise<void> => {
  try {
    await apiClient.post('/upload/clear-and-start-fresh');
  } catch (error) {
    console.error('Failed to clear all data:', error);
    throw new Error('Failed to clear all data');
  }
};

export const analyzeRepositoryStructure = async (repoUrl: string): Promise<{
  language: string;
  estimatedFiles: number;
  structure: string[];
}> => {
  try {
    const response = await apiClient.post('/repositories/analyze', { url: repoUrl });
    return response.data;
  } catch (error) {
    console.error('Failed to analyze repository:', error);
    throw new Error('Failed to analyze repository structure');
  }
};