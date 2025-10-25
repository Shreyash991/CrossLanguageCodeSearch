import React, { useState, useEffect } from 'react';
import { motion } from 'framer-motion';
import { Search, Filter, Loader2, AlertCircle } from 'lucide-react';
import { SearchRequest } from '../types';
import apiClient from '../api/client';

interface SearchInterfaceProps {
  onSearch: (request: SearchRequest) => void;
  isSearching: boolean;
}

const SearchInterface: React.FC<SearchInterfaceProps> = ({ onSearch, isSearching }) => {
  const [query, setQuery] = useState('');
  const [selectedLanguages, setSelectedLanguages] = useState<string[]>([]);
  const [maxResults, setMaxResults] = useState(10);
  const [uploadStats, setUploadStats] = useState<{totalSnippets: number; languageDistribution: any}>({totalSnippets: 0, languageDistribution: {}});

  // Fetch upload stats to show user if there's data to search
  useEffect(() => {
    const fetchStats = async () => {
      try {
        const response = await apiClient.get('/upload/stats');
        setUploadStats(response.data);
      } catch (error) {
        console.error('Failed to fetch upload stats:', error);
      }
    };
    fetchStats();
  }, []);

  const languages = [
    { id: 'JAVA', name: 'Java', color: 'bg-orange-500' },
    { id: 'PYTHON', name: 'Python', color: 'bg-blue-500' },
    { id: 'GO', name: 'Go', color: 'bg-cyan-500' },
    { id: 'JAVASCRIPT', name: 'JavaScript', color: 'bg-yellow-500' },
    { id: 'TYPESCRIPT', name: 'TypeScript', color: 'bg-blue-600' },
    { id: 'RUBY', name: 'Ruby', color: 'bg-red-500' },
    { id: 'SWIFT', name: 'Swift', color: 'bg-orange-600' },
    { id: 'KOTLIN', name: 'Kotlin', color: 'bg-purple-500' },
  ];

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (query.trim()) {
      console.log('Submitting search:', {
        query: query.trim(),
        languages: selectedLanguages.length > 0 ? selectedLanguages as any : undefined,
        maxResults,
      });
      onSearch({
        query: query.trim(),
        languages: selectedLanguages.length > 0 ? selectedLanguages as any : undefined,
        maxResults,
      });
    }
  };

  const toggleLanguage = (langId: string) => {
    setSelectedLanguages(prev =>
      prev.includes(langId)
        ? prev.filter(id => id !== langId)
        : [...prev, langId]
    );
  };

  return (
    <motion.div 
      className="card p-6 space-y-6"
      initial={{ opacity: 0, y: 20 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.5 }}
    >
      <div className="flex items-center space-x-3">
        <Search className="w-5 h-5 text-primary-400" />
        <h2 className="text-lg font-semibold text-white">Semantic Search</h2>
      </div>

      <form onSubmit={handleSubmit} className="space-y-4">
        {/* Search Input */}
        <div>
          <label className="block text-sm font-medium text-gray-300 mb-2">
            Search Query
          </label>
          <textarea
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="e.g., 'Where is the equivalent of PaymentProcessor.java in our Python repo?'"
            className="input-field w-full h-24 resize-none"
            disabled={isSearching}
          />
        </div>

        {/* Language Filter */}
        <div>
          <label className="flex items-center space-x-2 text-sm font-medium text-gray-300 mb-3">
            <Filter className="w-4 h-4" />
            <span>Filter by Languages (optional)</span>
          </label>
          <div className="flex flex-wrap gap-2">
            {languages.map(lang => (
              <button
                key={lang.id}
                type="button"
                onClick={() => toggleLanguage(lang.id)}
                className={`px-3 py-1.5 rounded-lg text-sm font-medium transition-all ${
                  selectedLanguages.includes(lang.id)
                    ? `${lang.color} text-white shadow-lg`
                    : 'bg-dark-800 text-gray-300 hover:bg-dark-700'
                }`}
              >
                {lang.name}
              </button>
            ))}
          </div>
        </div>

        {/* Max Results */}
        <div>
          <label className="block text-sm font-medium text-gray-300 mb-2">
            Max Results: {maxResults}
          </label>
          <input
            type="range"
            min="5"
            max="50"
            value={maxResults}
            onChange={(e) => setMaxResults(parseInt(e.target.value))}
            className="w-full accent-primary-500"
            disabled={isSearching}
          />
        </div>

        {/* Search Button */}
        <button
          type="submit"
          disabled={!query.trim() || isSearching}
          className="btn-primary w-full flex items-center justify-center space-x-2 disabled:opacity-50 disabled:cursor-not-allowed"
        >
          {isSearching ? (
            <>
              <Loader2 className="w-4 h-4 animate-spin" />
              <span>Searching...</span>
            </>
          ) : (
            <>
              <Search className="w-4 h-4" />
              <span>Search Code</span>
            </>
          )}
        </button>
      </form>

      {/* Upload Stats Warning */}
      {uploadStats.totalSnippets === 0 && (
        <div className="flex items-start space-x-3 p-4 bg-yellow-500/10 border border-yellow-500/20 rounded-lg mt-4">
          <AlertCircle className="w-5 h-5 text-yellow-400 mt-0.5 flex-shrink-0" />
          <div className="text-sm">
            <p className="text-yellow-300 font-medium mb-1">No Code Files Uploaded</p>
            <p className="text-yellow-200/80">
              Switch to the Upload tab to add code files before searching. You need to upload files to get search results.
            </p>
          </div>
        </div>
      )}

      {/* Upload Stats */}
      {uploadStats.totalSnippets > 0 && (
        <div className="mt-4 p-3 bg-green-500/10 border border-green-500/20 rounded-lg">
          <div className="text-sm text-green-300">
            <span className="font-medium">{uploadStats.totalSnippets}</span> code snippets available for search
          </div>
        </div>
      )}

      {/* Example Queries */}
      <div className="border-t border-dark-700 pt-4">
        <p className="text-sm font-medium text-gray-300 mb-2">Example queries:</p>
        <div className="space-y-1">
          {[
            "authentication logic",
            "error handling patterns", 
            "database connection setup"
          ].map((example, index) => (
            <button
              key={index}
              onClick={() => setQuery(example)}
              className="block text-xs text-gray-400 hover:text-primary-400 transition-colors"
              disabled={isSearching}
            >
              "{example}"
            </button>
          ))}
        </div>
      </div>
    </motion.div>
  );
};

export default SearchInterface;