package com.crosslang.codemapper.controller;

import com.crosslang.codemapper.model.Repository;
import com.crosslang.codemapper.service.RepositoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/repositories")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class RepositoryController {
    
    @Autowired
    private RepositoryService repositoryService;
    
    /**
     * Get all repositories
     */
    @GetMapping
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
    @PostMapping("/connect")
    public ResponseEntity<Repository> connectRepository(@RequestBody Repository repository) {
        try {
            Repository savedRepo = repositoryService.connectRepository(repository);
            return ResponseEntity.ok(savedRepo);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Delete/disconnect a repository
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> disconnectRepository(@PathVariable String id) {
        try {
            repositoryService.disconnectRepository(id);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Repository disconnected successfully");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
    
    /**
     * Update repository status
     */
    @PostMapping("/{id}/sync")
    public ResponseEntity<Repository> syncRepository(@PathVariable String id) {
        try {
            Repository updatedRepo = repositoryService.syncRepository(id);
            return ResponseEntity.ok(updatedRepo);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Get repository statistics
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getRepositoryStats() {
        try {
            Map<String, Object> stats = repositoryService.getRepositoryStats();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}