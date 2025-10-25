export enum ProgrammingLanguage {
  JAVA = 'JAVA',
  PYTHON = 'PYTHON',
  GO = 'GO',
  JAVASCRIPT = 'JAVASCRIPT',
  TYPESCRIPT = 'TYPESCRIPT',
  RUBY = 'RUBY',
  SWIFT = 'SWIFT',
  KOTLIN = 'KOTLIN',
  CPP = 'CPP',
  CSHARP = 'CSHARP',
  OTHER = 'OTHER'
}

export interface Repository {
  id: string;
  url: string;
  name: string;
  language: ProgrammingLanguage;
  status: 'pending' | 'connected' | 'error';
  branch?: string;
  lastSync?: string;
  codeSnippetCount?: number;
}

export interface CodeSnippet {
  id: number;
  fileName: string;
  filePath: string;
  language: ProgrammingLanguage;
  content: string;
  functionName: string;
  description?: string;
  startLine?: number;
  endLine?: number;
  embeddingId?: string;
  repositoryId?: string;
  repositoryName?: string;
  createdAt: string;
  updatedAt: string;
}

export interface SearchRequest {
  query: string;
  languages?: ProgrammingLanguage[];
  repositories?: string[];
  maxResults?: number;
  similarityThreshold?: number;
}

export interface SearchResult {
  codeSnippet: CodeSnippet;
  similarityScore: number;
  explanation?: string;
  crossLanguageMapping?: string;
  repositoryContext?: {
    name: string;
    language: ProgrammingLanguage;
    relatedFiles?: string[];
  };
}

export interface RepositoryUploadRequest {
  repositories: Repository[];
  analysisOptions?: {
    includeTests: boolean;
    includeComments: boolean;
    maxFileSize: number;
  };
}

export interface UploadResponse {
  processed: number;
  message: string;
  snippets?: CodeSnippet[];
  repositories?: Repository[];
}

export interface UploadStats {
  totalSnippets: number;
  languageDistribution: Record<string, number>;
}

export interface ApiResponse<T> {
  data: T;
  error?: string;
  message?: string;
}