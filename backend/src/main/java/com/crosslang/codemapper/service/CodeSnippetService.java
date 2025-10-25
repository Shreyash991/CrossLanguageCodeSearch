package com.crosslang.codemapper.service;

import com.crosslang.codemapper.model.CodeSnippet;
import com.crosslang.codemapper.model.ProgrammingLanguage;
import com.crosslang.codemapper.repository.CodeSnippetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class CodeSnippetService {
    
    @Autowired
    private CodeSnippetRepository codeSnippetRepository;
    
    /**
     * Save a code snippet to the database
     */
    public CodeSnippet saveCodeSnippet(CodeSnippet codeSnippet) {
        return codeSnippetRepository.save(codeSnippet);
    }
    
    /**
     * Find code snippet by ID
     */
    public Optional<CodeSnippet> findById(Long id) {
        return codeSnippetRepository.findById(id);
    }
    
    /**
     * Find code snippet by embedding ID
     */
    public CodeSnippet findByEmbeddingId(String embeddingId) {
        return codeSnippetRepository.findByEmbeddingId(embeddingId);
    }
    
    /**
     * Find all code snippets by language
     */
    public List<CodeSnippet> findByLanguage(ProgrammingLanguage language) {
        return codeSnippetRepository.findByLanguage(language);
    }
    
    /**
     * Find code snippets by file name
     */
    public List<CodeSnippet> findByFileName(String fileName) {
        return codeSnippetRepository.findByFileNameContainingIgnoreCase(fileName);
    }
    
    /**
     * Find code snippets by function name
     */
    public List<CodeSnippet> findByFunctionName(String functionName) {
        return codeSnippetRepository.findByFunctionNameContainingIgnoreCase(functionName);
    }
    
    /**
     * Get all code snippets
     */
    public List<CodeSnippet> findAll() {
        return codeSnippetRepository.findAll();
    }
    
    /**
     * Delete code snippet by ID
     */
    public void deleteById(Long id) {
        codeSnippetRepository.deleteById(id);
    }
    
    /**
     * Delete all code snippets
     */
    public void deleteAll() {
        codeSnippetRepository.deleteAll();
    }
    
    /**
     * Count total code snippets
     */
    public long count() {
        return codeSnippetRepository.count();
    }
    
    /**
     * Count code snippets by language
     */
    public long countByLanguage(ProgrammingLanguage language) {
        return codeSnippetRepository.countByLanguage(language);
    }
    
    /**
     * Check if code snippet exists by embedding ID
     */
    public boolean existsByEmbeddingId(String embeddingId) {
        return codeSnippetRepository.existsByEmbeddingId(embeddingId);
    }
    
    /**
     * Count code snippets by file name pattern
     */
    public long countByFileName(String fileNamePattern) {
        return codeSnippetRepository.countByFileNameContainingIgnoreCase(fileNamePattern);
    }
    
    /**
     * Count code snippets by repository URL
     */
    public long countByRepositoryUrl(String repositoryUrl) {
        return codeSnippetRepository.countByRepositoryUrl(repositoryUrl);
    }
    
    /**
     * Find code snippets by repository URL
     */
    public List<CodeSnippet> findByRepositoryUrl(String repositoryUrl) {
        return codeSnippetRepository.findByRepositoryUrl(repositoryUrl);
    }
    
    /**
     * Delete code snippets by repository URL
     */
    public void deleteByRepositoryUrl(String repositoryUrl) {
        List<CodeSnippet> snippets = codeSnippetRepository.findByRepositoryUrl(repositoryUrl);
        codeSnippetRepository.deleteAll(snippets);
    }
    
    /**
     * Clear all code snippets and start fresh
     */
    public void clearAllAndStartFresh() {
        codeSnippetRepository.deleteAll();
    }
}