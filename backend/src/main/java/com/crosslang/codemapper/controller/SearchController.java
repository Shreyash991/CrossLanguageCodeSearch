package com.crosslang.codemapper.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.crosslang.codemapper.model.Repository;
import com.crosslang.codemapper.model.SearchRequest;
import com.crosslang.codemapper.model.SearchResult;
import com.crosslang.codemapper.service.EmbeddingService;
import com.crosslang.codemapper.service.RepositoryService;

@RestController
@RequestMapping("/search")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class SearchController {
    
    @Autowired
    private EmbeddingService embeddingService;
    
    @Autowired
    private RepositoryService repositoryService;
    
    @PostMapping
    public ResponseEntity<List<SearchResult>> searchCode(@RequestBody SearchRequest request) {
        try {
            if (request.getQuery() == null || request.getQuery().trim().isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            
            List<SearchResult> results = embeddingService.searchSimilarCode(request);
            return ResponseEntity.ok(results);
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping
    public ResponseEntity<List<SearchResult>> quickSearch(@RequestParam String q) {
        try {
            SearchRequest request = new SearchRequest(q);
            List<SearchResult> results = embeddingService.searchSimilarCode(request);
            return ResponseEntity.ok(results);
            
        } catch (Exception e) {
            System.err.println("Quick search error: " + e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
    
    // Repository endpoints (for compatibility with frontend)
    
    /**
     * Get all repositories
     */
    @GetMapping("/repositories")
    public ResponseEntity<List<Repository>> getAllRepositories() {
        try {
            List<Repository> repositories = repositoryService.getAllRepositories();
            return ResponseEntity.ok(repositories);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Connect/add a new repository
     */
    @PostMapping("/repositories")
    public ResponseEntity<Repository> connectRepository(@RequestBody Repository repository) {
        try {
            Repository savedRepo = repositoryService.connectRepository(repository);
            return ResponseEntity.ok(savedRepo);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}