import React, { useState, useEffect } from 'react';
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import { motion } from 'framer-motion';
import Navbar from './components/Navbar';
import Hero from './components/Hero';
import SearchInterface from './components/SearchInterface';
import UploadSection from './components/UploadSection';
import ResultsGrid from './components/ResultsGrid';
import { SearchResult, SearchRequest, Repository } from './types';
import { searchCode } from './api/search';
import './App.css';

function App() {
  const [searchResults, setSearchResults] = useState<SearchResult[]>([]);
  const [isSearching, setIsSearching] = useState(false);
  const [activeView, setActiveView] = useState<'search' | 'upload'>('search');
  const [repositories, setRepositories] = useState<Repository[]>([]);

  // Load repositories from localStorage on app startup
  useEffect(() => {
    const savedRepos = localStorage.getItem('repositories');
    if (savedRepos) {
      try {
        setRepositories(JSON.parse(savedRepos));
      } catch (error) {
        console.error('Failed to load repositories from localStorage:', error);
      }
    }
  }, []);

  const [searchError, setSearchError] = useState<string | null>(null);

  const handleSearch = async (request: SearchRequest) => {
    console.log('handleSearch called with:', request);
    setIsSearching(true);
    setSearchError(null);
    try {
      console.log('Making search API call...');
      const results = await searchCode(request);
      console.log('Search results received:', results);
      setSearchResults(results);
    } catch (error: any) {
      console.error('Search failed:', error);
      setSearchError(error.message || 'Search failed. Please try again.');
      setSearchResults([]);
    } finally {
      setIsSearching(false);
    }
  };

  return (
    <Router>
      <div className="min-h-screen bg-gradient-to-br from-dark-950 via-dark-900 to-dark-950">
        <Navbar activeView={activeView} setActiveView={setActiveView} />
        
        <main className="relative">
          <Routes>
            <Route path="/" element={
              <>
                <Hero />
                
                {/* Main Content Grid */}
                <div className="container mx-auto px-6 py-12">
                  <div className="grid grid-cols-1 lg:grid-cols-12 gap-8">
                    
                    {/* Left Sidebar - Search/Upload Interface */}
                    <motion.div 
                      className="lg:col-span-4"
                      initial={{ opacity: 0, x: -20 }}
                      animate={{ opacity: 1, x: 0 }}
                      transition={{ duration: 0.5 }}
                    >
                      <div className="sticky top-24 space-y-6">
                        
                        {/* View Toggle */}
                        <div className="flex p-1 bg-dark-900 rounded-lg">
                          <button
                            onClick={() => setActiveView('search')}
                            className={`flex-1 px-4 py-2 rounded-md text-sm font-medium transition-all ${
                              activeView === 'search'
                                ? 'bg-primary-600 text-white shadow-sm'
                                : 'text-gray-400 hover:text-white'
                            }`}
                          >
                            Search
                          </button>
                          <button
                            onClick={() => setActiveView('upload')}
                            className={`flex-1 px-4 py-2 rounded-md text-sm font-medium transition-all ${
                              activeView === 'upload'
                                ? 'bg-primary-600 text-white shadow-sm'
                                : 'text-gray-400 hover:text-white'
                            }`}
                          >
                            Upload
                          </button>
                        </div>

                        {/* Search Interface */}
                        {activeView === 'search' && (
                          <SearchInterface 
                            onSearch={handleSearch} 
                            isSearching={isSearching}
                          />
                        )}

                        {/* Upload Interface */}
                        {activeView === 'upload' && (
                          <UploadSection 
                            repositories={repositories}
                            setRepositories={setRepositories}
                          />
                        )}
                        
                      </div>
                    </motion.div>

                    {/* Main Content Area */}
                    <motion.div 
                      className="lg:col-span-8"
                      initial={{ opacity: 0, y: 20 }}
                      animate={{ opacity: 1, y: 0 }}
                      transition={{ duration: 0.5, delay: 0.2 }}
                    >
                      <ResultsGrid 
                        results={searchResults} 
                        isLoading={isSearching}
                        error={searchError}
                      />
                    </motion.div>
                  </div>
                </div>
              </>
            } />
          </Routes>
        </main>

        {/* Background Effects */}
        <div className="fixed inset-0 pointer-events-none">
          <div className="absolute inset-0 bg-gradient-to-br from-primary-500/5 via-transparent to-purple-500/5" />
          <div className="absolute top-1/4 left-1/4 w-64 h-64 bg-primary-500/10 rounded-full blur-3xl" />
          <div className="absolute bottom-1/4 right-1/4 w-64 h-64 bg-purple-500/10 rounded-full blur-3xl" />
        </div>
      </div>
    </Router>
  );
}

export default App;