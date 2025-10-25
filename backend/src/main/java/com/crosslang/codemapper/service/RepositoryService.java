package com.crosslang.codemapper.service;

import com.crosslang.codemapper.model.Repository;
import com.crosslang.codemapper.model.ProgrammingLanguage;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RepositoryService {
    
    // In-memory storage for repositories (in production, use a database)
    private final Map<String, Repository> repositories = new ConcurrentHashMap<>();
    
    /**
     * Get all repositories
     */
    public List<Repository> getAllRepositories() {
        return new ArrayList<>(repositories.values());
    }
    
    /**
     * Connect/add a new repository
     */
    public Repository connectRepository(Repository repository) {
        try {
            // Set ID if not provided
            if (repository.getId() == null || repository.getId().isEmpty()) {
                repository.setId(generateRepositoryId(repository.getUrl()));
            }
            
            // Extract name from URL if not provided
            if (repository.getName() == null || repository.getName().isEmpty()) {
                repository.setName(extractNameFromUrl(repository.getUrl()));
            }
            
            // Set timestamps
            repository.setCreatedAt(LocalDateTime.now());
            repository.setUpdatedAt(LocalDateTime.now());
            
            // Simulate repository connection process
            repository.setStatus(Repository.RepositoryStatus.CONNECTED);
            repository.setLastSync(LocalDateTime.now());
            repository.setBranch("main"); // Default branch
            repository.setCodeSnippetCount(0); // Will be updated when code is processed
            
            // Store repository
            repositories.put(repository.getId(), repository);
            
            return repository;
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to connect repository: " + e.getMessage(), e);
        }
    }
    
    /**
     * Disconnect/delete a repository
     */
    public void disconnectRepository(String id) {
        if (!repositories.containsKey(id)) {
            throw new RuntimeException("Repository not found: " + id);
        }
        
        repositories.remove(id);
    }
    
    /**
     * Sync repository (update status and code snippet count)
     */
    public Repository syncRepository(String id) {
        Repository repository = repositories.get(id);
        
        if (repository == null) {
            throw new RuntimeException("Repository not found: " + id);
        }
        
        // Simulate sync process
        repository.setLastSync(LocalDateTime.now());
        repository.setStatus(Repository.RepositoryStatus.CONNECTED);
        repository.setUpdatedAt(LocalDateTime.now());
        
        return repository;
    }
    
    /**
     * Get repository statistics
     */
    public Map<String, Object> getRepositoryStats() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalRepositories", repositories.size());
        
        // Count by status
        Map<String, Long> statusCounts = new HashMap<>();
        repositories.values().forEach(repo -> {
            String status = repo.getStatus().getValue();
            statusCounts.put(status, statusCounts.getOrDefault(status, 0L) + 1);
        });
        stats.put("byStatus", statusCounts);
        
        // Count by language
        Map<String, Long> languageCounts = new HashMap<>();
        repositories.values().forEach(repo -> {
            String language = repo.getLanguage().getDisplayName();
            languageCounts.put(language, languageCounts.getOrDefault(language, 0L) + 1);
        });
        stats.put("byLanguage", languageCounts);
        
        return stats;
    }
    
    /**
     * Find repository by ID
     */
    public Repository findById(String id) {
        return repositories.get(id);
    }
    
    /**
     * Update repository code snippet count
     */
    public void updateCodeSnippetCount(String repositoryId, int count) {
        Repository repository = repositories.get(repositoryId);
        if (repository != null) {
            repository.setCodeSnippetCount(count);
            repository.setUpdatedAt(LocalDateTime.now());
        }
    }
    
    /**
     * Generate repository ID from URL
     */
    private String generateRepositoryId(String url) {
        return String.valueOf(Math.abs((url + System.currentTimeMillis()).hashCode()));
    }
    
    /**
     * Extract repository name from URL
     */
    private String extractNameFromUrl(String url) {
        if (url == null || url.isEmpty()) {
            return "Unknown Repository";
        }
        
        // Extract name from GitHub URL
        String[] parts = url.split("/");
        if (parts.length >= 2) {
            return parts[parts.length - 1];
        }
        
        return "Unknown Repository";
    }
}