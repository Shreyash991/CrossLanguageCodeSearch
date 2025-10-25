import React from 'react';
import { motion } from 'framer-motion';
import { Code, Search, Upload, Github } from 'lucide-react';

interface NavbarProps {
  activeView: 'search' | 'upload';
  setActiveView: (view: 'search' | 'upload') => void;
}

const Navbar: React.FC<NavbarProps> = ({ activeView, setActiveView }) => {
  return (
    <motion.nav 
      className="sticky top-0 z-50 glass-effect border-b border-dark-700/50"
      initial={{ y: -100, opacity: 0 }}
      animate={{ y: 0, opacity: 1 }}
      transition={{ duration: 0.5 }}
    >
      <div className="container mx-auto px-6">
        <div className="flex items-center justify-between h-16">
          
          {/* Logo */}
          <motion.div 
            className="flex items-center space-x-3"
            whileHover={{ scale: 1.05 }}
          >
            <div className="p-2 bg-primary-600 rounded-lg">
              <Code className="w-6 h-6 text-white" />
            </div>
            <div>
              <h1 className="text-xl font-bold text-gradient">
                Cross-Language Mapper
              </h1>
              <p className="text-xs text-gray-400">RAG-Powered Code Intelligence</p>
            </div>
          </motion.div>

          {/* Navigation Links */}
          <div className="hidden md:flex items-center space-x-1">
            <NavButton
              icon={Search}
              label="Search"
              isActive={activeView === 'search'}
              onClick={() => setActiveView('search')}
            />
            <NavButton
              icon={Upload}
              label="Upload"
              isActive={activeView === 'upload'}
              onClick={() => setActiveView('upload')}
            />
          </div>

          {/* GitHub Link */}
          <motion.a
            href="https://github.com/your-username/cross-language-mapper"
            target="_blank"
            rel="noopener noreferrer"
            className="flex items-center space-x-2 px-4 py-2 text-gray-400 hover:text-white transition-colors"
            whileHover={{ scale: 1.05 }}
            whileTap={{ scale: 0.95 }}
          >
            <Github className="w-5 h-5" />
            <span className="hidden sm:inline">GitHub</span>
          </motion.a>
          
        </div>
      </div>
    </motion.nav>
  );
};

interface NavButtonProps {
  icon: React.ComponentType<any>;
  label: string;
  isActive: boolean;
  onClick: () => void;
}

const NavButton: React.FC<NavButtonProps> = ({ icon: Icon, label, isActive, onClick }) => {
  return (
    <motion.button
      onClick={onClick}
      className={`flex items-center space-x-2 px-4 py-2 rounded-lg text-sm font-medium transition-all ${
        isActive 
          ? 'bg-primary-600 text-white shadow-lg shadow-primary-600/25' 
          : 'text-gray-400 hover:text-white hover:bg-dark-800'
      }`}
      whileHover={{ scale: 1.05 }}
      whileTap={{ scale: 0.95 }}
    >
      <Icon className="w-4 h-4" />
      <span>{label}</span>
    </motion.button>
  );
};

export default Navbar;