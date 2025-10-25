import React from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { Loader2, Code, FileText, ExternalLink } from 'lucide-react';
import { SearchResult } from '../types';

interface ResultsGridProps {
  results: SearchResult[];
  isLoading: boolean;
  error?: string | null;
}

const ResultsGrid: React.FC<ResultsGridProps> = ({ results, isLoading, error }) => {
  
  if (isLoading) {
    return (
      <motion.div 
        className="flex flex-col items-center justify-center py-20"
        initial={{ opacity: 0 }}
        animate={{ opacity: 1 }}
      >
        <Loader2 className="w-8 h-8 text-primary-500 animate-spin mb-4" />
        <p className="text-gray-400">Searching across languages...</p>
      </motion.div>
    );
  }

  if (error) {
    return (
      <motion.div 
        className="text-center py-20"
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
      >
        <div className="w-16 h-16 bg-red-500/20 text-red-400 rounded-full flex items-center justify-center mx-auto mb-6">
          <ExternalLink className="w-8 h-8" />
        </div>
        <h3 className="text-xl font-semibold text-white mb-2">Search Error</h3>
        <p className="text-red-400 max-w-md mx-auto mb-4">{error}</p>
        <p className="text-gray-400 text-sm">
          Make sure the backend server is running on port 8080.
        </p>
      </motion.div>
    );
  }

  if (results.length === 0) {
    return (
      <motion.div 
        className="text-center py-20"
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
      >
        <Code className="w-16 h-16 text-gray-600 mx-auto mb-6" />
        <h3 className="text-xl font-semibold text-white mb-2">No Results Yet</h3>
        <p className="text-gray-400 max-w-md mx-auto">
          Upload some code files and start searching to see cross-language matches and AI explanations.
        </p>
      </motion.div>
    );
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h2 className="text-xl font-semibold text-white">
          Search Results ({results.length})
        </h2>
      </div>

      <AnimatePresence mode="popLayout">
        <div className="space-y-4">
          {results.map((result, index) => (
            <ResultCard 
              key={`${result.codeSnippet.id || result.codeSnippet.fileName}-${index}`} 
              result={result} 
              index={index} 
            />
          ))}
        </div>
      </AnimatePresence>
    </div>
  );
};

interface ResultCardProps {
  result: SearchResult;
  index: number;
}

const ResultCard: React.FC<ResultCardProps> = ({ result, index }) => {
  const { codeSnippet, similarityScore, explanation } = result;
  
  const getLanguageColor = (language: string) => {
    const colors: Record<string, string> = {
      JAVA: 'bg-orange-500',
      PYTHON: 'bg-blue-500', 
      GO: 'bg-cyan-500',
      JAVASCRIPT: 'bg-yellow-500',
      TYPESCRIPT: 'bg-blue-600',
    };
    return colors[language] || 'bg-gray-500';
  };

  return (
    <motion.div
      className="card-hover p-6 space-y-4"
      initial={{ opacity: 0, y: 20 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.3, delay: index * 0.1 }}
      layout
    >
      {/* Header */}
      <div className="flex items-start justify-between">
        <div className="flex items-center space-x-3">
          <div className={`px-2 py-1 ${getLanguageColor(codeSnippet.language)} rounded text-white text-xs font-medium`}>
            {codeSnippet.language}
          </div>
          <div className="text-gray-400 text-sm">
            <FileText className="w-4 h-4 inline mr-1" />
            {codeSnippet.fileName}
          </div>
        </div>
        <div className="flex items-center space-x-2">
          <div className="text-sm text-gray-400">
            {Math.round(similarityScore * 100)}% match
          </div>
          <div className="w-16 bg-dark-800 rounded-full h-2">
            <div 
              className="bg-primary-500 h-2 rounded-full transition-all duration-300"
              style={{ width: `${similarityScore * 100}%` }}
            />
          </div>
        </div>
      </div>

      {/* Function Name */}
      {codeSnippet.functionName && codeSnippet.functionName !== 'Unknown' && (
        <div className="text-lg font-medium text-white">
          {codeSnippet.functionName}
        </div>
      )}

      {/* Code Preview */}
      <div className="code-block">
        <div className="bg-dark-950 p-4 rounded-t-lg border-b border-dark-700">
          <div className="flex items-center justify-between">
            <span className="text-xs text-gray-400">{codeSnippet.filePath}</span>
            {codeSnippet.startLine && (
              <span className="text-xs text-gray-400">
                Lines {codeSnippet.startLine}-{codeSnippet.endLine}
              </span>
            )}
          </div>
        </div>
        <div className="p-4 bg-dark-900">
          <pre className="text-sm text-gray-300 overflow-x-auto">
            <code>{codeSnippet.content}</code>
          </pre>
        </div>
      </div>

      {/* AI Explanation */}
      {explanation && (
        <div className="bg-primary-500/10 border border-primary-500/20 rounded-lg p-4">
          <div className="flex items-start space-x-3">
            <div className="w-2 h-2 bg-primary-500 rounded-full mt-2 flex-shrink-0" />
            <div>
              <h4 className="text-primary-400 font-medium text-sm mb-1">AI Explanation</h4>
              <p className="text-gray-300 text-sm leading-relaxed">{explanation}</p>
            </div>
          </div>
        </div>
      )}

      {/* Actions */}
      <div className="flex items-center justify-between pt-2 border-t border-dark-700">
        <div className="text-xs text-gray-500">
          Updated {new Date(codeSnippet.updatedAt).toLocaleDateString()}
        </div>
        <button className="flex items-center space-x-2 text-primary-400 hover:text-primary-300 text-sm transition-colors">
          <ExternalLink className="w-4 h-4" />
          <span>View Details</span>
        </button>
      </div>
    </motion.div>
  );
};

export default ResultsGrid;