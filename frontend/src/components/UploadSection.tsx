import React, { useState, useEffect } from 'react';
import { motion } from 'framer-motion';
import { Upload, Database, AlertCircle, Github, Plus, X, Globe, Trash2 } from 'lucide-react';
import { Repository, ProgrammingLanguage } from '../types';
import { getRepositories, connectRepository, disconnectRepository, processGitHubRepository, clearAllData } from '../api/repositories';

interface UploadSectionProps {
  repositories: Repository[];
  setRepositories: React.Dispatch<React.SetStateAction<Repository[]>>;
}

const UploadSection: React.FC<UploadSectionProps> = ({ repositories, setRepositories }) => {
  const [uploadMethod, setUploadMethod] = useState<'zip' | 'github'>('zip');
  const [newRepoUrl, setNewRepoUrl] = useState('');
  const [newRepoLanguage, setNewRepoLanguage] = useState<ProgrammingLanguage>(ProgrammingLanguage.JAVA);
  const [isConnecting, setIsConnecting] = useState(false);
  const [isClearing, setIsClearing] = useState(false);

  // Load repositories on component mount
  useEffect(() => {
    loadRepositories();
  }, []);

  const loadRepositories = async () => {
    try {
      // For now, load from localStorage since backend repository endpoints aren't ready
      const savedRepos = localStorage.getItem('repositories');
      if (savedRepos) {
        const repos = JSON.parse(savedRepos);
        setRepositories(repos);
      } else {
        // Try backend API as fallback
        const repos = await getRepositories();
        setRepositories(repos);
      }
    } catch (error) {
      console.error('Failed to load repositories:', error);
      // Load from localStorage as fallback
      const savedRepos = localStorage.getItem('repositories');
      if (savedRepos) {
        setRepositories(JSON.parse(savedRepos));
      }
    }
  };

  const addRepository = async () => {
    if (!newRepoUrl.trim()) return;
    
    const newRepo: Repository = {
      id: Date.now().toString(),
      url: newRepoUrl,
      name: newRepoUrl.split('/').pop() || 'Unknown',
      language: newRepoLanguage,
      status: 'pending'
    };
    
    try {
      const updatedRepos = [...repositories, newRepo];
      setRepositories(updatedRepos);
      setNewRepoUrl('');
      
      // Save to localStorage for persistence
      localStorage.setItem('repositories', JSON.stringify(updatedRepos));
      
      // Try to connect to backend (will fail gracefully if endpoint doesn't exist)
      try {
        await connectRepository(newRepo);
        await loadRepositories(); // Refresh from server if successful
      } catch (backendError) {
        console.log('Backend repository endpoints not available, using local storage');
      }
    } catch (error) {
      console.error('Failed to add repository:', error);
    }
  };

  const removeRepository = async (id: string) => {
    try {
      const updatedRepos = repositories.filter(repo => repo.id !== id);
      setRepositories(updatedRepos);
      
      // Save to localStorage
      localStorage.setItem('repositories', JSON.stringify(updatedRepos));
      
      // Try to remove from backend
      try {
        await disconnectRepository(id);
      } catch (backendError) {
        console.log('Backend repository endpoints not available, using local storage');
      }
    } catch (error) {
      console.error('Failed to remove repository:', error);
    }
  };

  const connectRepositories = async () => {
    setIsConnecting(true);
    try {
      const pendingRepos = repositories.filter(repo => repo.status === 'pending');
      
      // Process each GitHub repository (backend handles duplicate prevention)
      for (const repo of pendingRepos) {
        try {
          console.log(`Processing GitHub repository: ${repo.name}`);
          // Pass clearExisting flag to only clear THIS specific repository's data
          const result = await processGitHubRepository(repo.url, repo.language, false);
          console.log(`Repository processed successfully:`, result);
          
          // Update status to connected
          const updatedRepos = repositories.map(r => 
            r.id === repo.id ? { ...r, status: 'connected' as const } : r
          );
          setRepositories(updatedRepos);
          localStorage.setItem('repositories', JSON.stringify(updatedRepos));
          
        } catch (error) {
          console.error(`Failed to process repository ${repo.name}:`, error);
          
          // Update status to error
          const updatedRepos = repositories.map(r => 
            r.id === repo.id ? { ...r, status: 'error' as const } : r
          );
          setRepositories(updatedRepos);
          localStorage.setItem('repositories', JSON.stringify(updatedRepos));
        }
      }
      
    } catch (error) {
      console.error('Failed to connect repositories:', error);
    } finally {
      setIsConnecting(false);
    }
  };

  const clearAllRepositories = async () => {
    setIsClearing(true);
    try {
      // Clear all data from backend
      await clearAllData();
      
      // Clear repositories from frontend
      setRepositories([]);
      localStorage.removeItem('repositories');
      
      console.log('All repositories and code data cleared successfully');
    } catch (error) {
      console.error('Failed to clear repositories:', error);
    } finally {
      setIsClearing(false);
    }
  };

  return (
    <motion.div 
      className="card p-6 space-y-6"
      initial={{ opacity: 0, y: 20 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.5 }}
    >
      <div className="flex items-center space-x-3">
        <Upload className="w-5 h-5 text-primary-400" />
        <h2 className="text-lg font-semibold text-white">Connect Code Sources</h2>
      </div>

      {/* Method Selector */}
      <div className="flex space-x-1 bg-dark-800 p-1 rounded-lg">
        <button
          onClick={() => setUploadMethod('zip')}
          className={`flex-1 flex items-center justify-center space-x-2 px-4 py-2 rounded-md text-sm font-medium transition-colors ${
            uploadMethod === 'zip' 
              ? 'bg-primary-600 text-white' 
              : 'text-gray-400 hover:text-white'
          }`}
        >
          <Upload className="w-4 h-4" />
          <span>Upload ZIP</span>
        </button>
        <button
          onClick={() => setUploadMethod('github')}
          className={`flex-1 flex items-center justify-center space-x-2 px-4 py-2 rounded-md text-sm font-medium transition-colors ${
            uploadMethod === 'github' 
              ? 'bg-primary-600 text-white' 
              : 'text-gray-400 hover:text-white'
          }`}
        >
          <Github className="w-4 h-4" />
          <span>GitHub Repos</span>
        </button>
      </div>

      {/* ZIP Upload Method */}
      {uploadMethod === 'zip' && (
        <div className="border-2 border-dashed border-dark-600 rounded-lg p-8 text-center hover:border-primary-500 transition-colors">
          <Database className="w-12 h-12 text-gray-400 mx-auto mb-4" />
          <h3 className="text-lg font-medium text-white mb-2">Upload Repository</h3>
          <p className="text-gray-400 mb-4">
            Drag & drop your code files or repository ZIP
          </p>
          <button className="btn-primary">
            Choose Files
          </button>
        </div>
      )}

      {/* GitHub Repository Method */}
      {uploadMethod === 'github' && (
        <div className="space-y-4">
          {/* Add Repository Form */}
          <div className="bg-dark-800 p-4 rounded-lg space-y-4">
            <h3 className="text-sm font-medium text-white">Add GitHub Repository</h3>
            
            <div className="space-y-3">
              <div>
                <label className="block text-xs font-medium text-gray-400 mb-1">
                  Repository URL
                </label>
                <div className="flex space-x-2">
                  <input
                    type="text"
                    value={newRepoUrl}
                    onChange={(e) => setNewRepoUrl(e.target.value)}
                    placeholder="https://github.com/company/payment-service-java"
                    className="flex-1 input-field text-sm"
                  />
                  <select
                    value={newRepoLanguage}
                    onChange={(e) => setNewRepoLanguage(e.target.value as ProgrammingLanguage)}
                    className="input-field text-sm"
                  >
                    <option value={ProgrammingLanguage.JAVA}>Java</option>
                    <option value={ProgrammingLanguage.PYTHON}>Python</option>
                    <option value={ProgrammingLanguage.GO}>Go</option>
                    <option value={ProgrammingLanguage.JAVASCRIPT}>JavaScript</option>
                    <option value={ProgrammingLanguage.TYPESCRIPT}>TypeScript</option>
                    <option value={ProgrammingLanguage.RUBY}>Ruby</option>
                    <option value={ProgrammingLanguage.SWIFT}>Swift</option>
                    <option value={ProgrammingLanguage.KOTLIN}>Kotlin</option>
                  </select>
                  <button
                    onClick={addRepository}
                    className="btn-primary px-3 py-2"
                    disabled={!newRepoUrl.trim()}
                  >
                    <Plus className="w-4 h-4" />
                  </button>
                </div>
              </div>
            </div>
          </div>

          {/* Repository List */}
          {repositories.length > 0 && (
            <div className="space-y-3">
              <h4 className="text-sm font-medium text-gray-300">Connected Repositories:</h4>
              
              {/* Info about connect behavior */}
              {repositories.some(repo => repo.status === 'pending') && (
                <div className="bg-blue-500/10 border border-blue-500/20 rounded-lg p-3">
                  <div className="flex items-start space-x-2">
                    <AlertCircle className="w-4 h-4 text-blue-400 mt-0.5 flex-shrink-0" />
                    <div className="text-xs text-blue-300">
                      <p className="font-medium mb-1">Smart Repository Management</p>
                      <p>New repositories will be added to your existing collection. If a repository already exists, it will be updated. Use "Clear All" button below to start fresh.</p>
                    </div>
                  </div>
                </div>
              )}
              
              {repositories.map((repo) => (
                <div key={repo.id} className="flex items-center justify-between bg-dark-800 p-3 rounded-lg">
                  <div className="flex items-center space-x-3">
                    <Github className="w-4 h-4 text-gray-400" />
                    <div>
                      <p className="text-sm font-medium text-white">{repo.name}</p>
                      <p className="text-xs text-gray-400">{repo.url}</p>
                    </div>
                    <span className={`px-2 py-1 text-xs rounded-full ${
                      repo.language === ProgrammingLanguage.JAVA ? 'bg-orange-500/20 text-orange-300' :
                      repo.language === ProgrammingLanguage.PYTHON ? 'bg-green-500/20 text-green-300' :
                      repo.language === ProgrammingLanguage.JAVASCRIPT ? 'bg-yellow-500/20 text-yellow-300' :
                      'bg-blue-500/20 text-blue-300'
                    }`}>
                      {repo.language}
                    </span>
                  </div>
                  <div className="flex items-center space-x-2">
                    <span className={`w-2 h-2 rounded-full ${
                      repo.status === 'connected' ? 'bg-green-400' :
                      repo.status === 'error' ? 'bg-red-400' :
                      'bg-yellow-400'
                    }`} />
                    <button
                      onClick={() => removeRepository(repo.id)}
                      className="text-gray-400 hover:text-red-400 transition-colors"
                    >
                      <X className="w-4 h-4" />
                    </button>
                  </div>
                </div>
              ))}
              
              {repositories.some(repo => repo.status === 'pending') && (
                <button 
                  onClick={connectRepositories}
                  disabled={isConnecting}
                  className="btn-primary w-full disabled:opacity-50"
                >
                  {isConnecting ? (
                    <>
                      <div className="animate-spin rounded-full h-4 w-4 border-b-2 border-white mr-2"></div>
                      Connecting...
                    </>
                  ) : (
                    <>
                      <Globe className="w-4 h-4 mr-2" />
                      Connect All Repositories
                    </>
                  )}
                </button>
              )}
              
              {/* Clear All Button */}
              {repositories.length > 0 && (
                <button 
                  onClick={clearAllRepositories}
                  disabled={isClearing || isConnecting}
                  className="w-full flex items-center justify-center space-x-2 px-4 py-2 bg-red-600 hover:bg-red-700 text-white rounded-lg transition-colors disabled:opacity-50"
                >
                  {isClearing ? (
                    <>
                      <div className="animate-spin rounded-full h-4 w-4 border-b-2 border-white"></div>
                      <span>Clearing...</span>
                    </>
                  ) : (
                    <>
                      <Trash2 className="w-4 h-4" />
                      <span>Clear All Repositories & Data</span>
                    </>
                  )}
                </button>
              )}
            </div>
          )}

          {/* Quick Setup Examples */}
          <div className="bg-dark-900/50 p-4 rounded-lg">
            <h4 className="text-sm font-medium text-gray-300 mb-3">Quick Setup Examples:</h4>
            <div className="space-y-2 text-xs">
              <div className="flex justify-between items-center text-gray-400">
                <span>📊 Analytics Service</span>
                <span className="text-green-300">Python</span>
              </div>
              <div className="flex justify-between items-center text-gray-400">
                <span>🚀 Payment API</span>
                <span className="text-orange-300">Java</span>
              </div>
              <div className="flex justify-between items-center text-gray-400">
                <span>🌐 Web Frontend</span>
                <span className="text-yellow-300">JavaScript</span>
              </div>
              <div className="flex justify-between items-center text-gray-400">
                <span>📱 Mobile Backend</span>
                <span className="text-blue-300">Go</span>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Supported Languages */}
      <div>
        <h4 className="text-sm font-medium text-gray-300 mb-3">Supported Languages:</h4>
        <div className="flex flex-wrap gap-2">
          {['Java', 'Python', 'Go', 'JavaScript', 'TypeScript', 'Ruby', 'Swift', 'Kotlin'].map((lang) => (
            <span 
              key={lang}
              className="px-3 py-1 bg-dark-800 text-gray-300 rounded-lg text-sm"
            >
              {lang}
            </span>
          ))}
        </div>
      </div>

      {/* Info */}
      <div className="flex items-start space-x-3 p-4 bg-blue-500/10 border border-blue-500/20 rounded-lg">
        <AlertCircle className="w-5 h-5 text-blue-400 mt-0.5 flex-shrink-0" />
        <div className="text-sm text-blue-300">
          <p className="font-medium mb-1">Enterprise Features</p>
          <p>
            {uploadMethod === 'zip' 
              ? 'Upload up to 10MB of code files. Processing uses OpenAI\'s free tier.'
              : 'Connect multiple repositories for cross-language code intelligence. Perfect for microservices architecture.'
            }
          </p>
        </div>
      </div>
    </motion.div>
  );
};

export default UploadSection;