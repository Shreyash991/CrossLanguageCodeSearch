import { SearchRequest, SearchResult } from '../types';
import apiClient from './client';

export const searchCode = async (request: SearchRequest): Promise<SearchResult[]> => {
  try {
    const response = await apiClient.post('/search', request);
    return response.data;
  } catch (error) {
    console.error('Search API error:', error);
    throw error;
  }
};

export const quickSearch = async (query: string): Promise<SearchResult[]> => {
  try {
    const response = await apiClient.get('/search', {
      params: { q: query }
    });
    return response.data;
  } catch (error) {
    console.error('Quick search API error:', error);
    throw error;
  }
};