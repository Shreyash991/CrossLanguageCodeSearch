package com.crosslang.codemapper.controller;

import com.crosslang.codemapper.model.CodeSnippet;
import com.crosslang.codemapper.model.ProgrammingLanguage;
import com.crosslang.codemapper.service.CodeProcessingService;
import com.crosslang.codemapper.service.CodeSnippetService;
import com.crosslang.codemapper.service.EmbeddingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/upload")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class UploadController {
    
    @Autowired
    private CodeProcessingService codeProcessingService;
    
    @Autowired
    private EmbeddingService embeddingService;
    
    @Autowired
    private CodeSnippetService codeSnippetService;
    
    /**
     * Upload and process code files
     */
    @PostMapping("/files")
    public ResponseEntity<Map<String, Object>> uploadFiles(@RequestParam("files") MultipartFile[] files) {
        try {
            List<CodeSnippet> processedSnippets = codeProcessingService.processFiles(files);
            
            // Store embeddings for all processed snippets
            embeddingService.batchStoreEmbeddings(processedSnippets);
            
            Map<String, Object> response = new HashMap<>();
            response.put("processed", processedSnippets.size());
            response.put("message", "Files uploaded and processed successfully");
            response.put("snippets", processedSnippets);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
    
    /**
     * Upload a single repository as ZIP
     */
    @PostMapping("/repository")
    public ResponseEntity<Map<String, Object>> uploadRepository(@RequestParam("repository") MultipartFile file) {
        try {
            List<CodeSnippet> processedSnippets = codeProcessingService.processRepository(file);
            
            // Store embeddings for all processed snippets
            embeddingService.batchStoreEmbeddings(processedSnippets);
            
            Map<String, Object> response = new HashMap<>();
            response.put("processed", processedSnippets.size());
            response.put("message", "Repository uploaded and processed successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
    
    /**
     * Get upload statistics
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getUploadStats() {
        try {
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalSnippets", codeSnippetService.count());
            
            // Get language distribution
            Map<String, Long> languageStats = new HashMap<>();
            for (ProgrammingLanguage lang : ProgrammingLanguage.values()) {
                long count = codeSnippetService.countByLanguage(lang);
                if (count > 0) {
                    languageStats.put(lang.getDisplayName(), count);
                }
            }
            stats.put("languageDistribution", languageStats);
            
            return ResponseEntity.ok(stats);
            
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
    
    /**
     * Process GitHub repository URLs
     */
    @PostMapping("/github")
    public ResponseEntity<Map<String, Object>> processGitHubRepository(@RequestBody Map<String, String> request) {
        String repoUrl = null;
        
        try {
            repoUrl = request.get("url");
            String language = request.get("language");
            String clearExisting = request.get("clearExisting"); // New parameter to clear existing data
            
            if (repoUrl == null || repoUrl.trim().isEmpty()) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "Repository URL is required");
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            System.out.println("Processing GitHub repository: " + repoUrl);
            
            // Check if this repository has already been processed
            String repoName = extractRepoName(repoUrl);
            long existingCount = codeSnippetService.countByRepositoryUrl(repoUrl);
            
            // Always clear existing data when processing repositories to avoid duplicates
            if (existingCount > 0) {
                System.out.println("Clearing existing repository data for: " + repoUrl + " (found " + existingCount + " snippets)");
                embeddingService.deleteEmbeddingsByRepositoryUrl(repoUrl);
                codeSnippetService.deleteByRepositoryUrl(repoUrl);
            }
            
            // Process the actual GitHub repository
            System.out.println("Starting to clone and process repository...");
            List<CodeSnippet> processedSnippets = codeProcessingService.processGitHubRepository(repoUrl, language);
            
            System.out.println("Found " + processedSnippets.size() + " code snippets, storing embeddings...");
            
            // Store embeddings for all processed snippets with progress tracking
            int processed = 0;
            for (CodeSnippet snippet : processedSnippets) {
                try {
                    snippet.setRepositoryUrl(repoUrl); // Ensure repository URL is set
                    embeddingService.storeCodeEmbedding(snippet);
                    processed++;
                    
                    if (processed % 10 == 0) {
                        System.out.println("Processed " + processed + "/" + processedSnippets.size() + " embeddings");
                    }
                } catch (Exception e) {
                    System.err.println("Failed to process snippet " + snippet.getFileName() + ": " + e.getMessage());
                    // Continue with other snippets
                }
            }
            
            System.out.println("Successfully processed " + processed + " out of " + processedSnippets.size() + " snippets");
            
            Map<String, Object> response = new HashMap<>();
            response.put("processed", processed);
            response.put("message", "GitHub repository processed successfully");
            response.put("url", repoUrl);
            response.put("total_found", processedSnippets.size());
            response.put("cleared_existing", existingCount > 0);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("Error processing GitHub repository " + repoUrl + ": " + e.getMessage());
            e.printStackTrace();
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to process repository: " + e.getMessage());
            errorResponse.put("url", repoUrl);
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
    

    
    private String extractRepoName(String repoUrl) {
        if (repoUrl == null || repoUrl.isEmpty()) {
            return "unknown-repo";
        }
        // Extract repo name from GitHub URL
        String[] parts = repoUrl.replaceAll("https?://", "").split("/");
        if (parts.length >= 3) {
            return parts[2]; // github.com/owner/repo -> repo
        }
        return "unknown-repo";
    }

    /**
     * Clear all uploaded data
     */
    @DeleteMapping("/clear")
    public ResponseEntity<Map<String, String>> clearData() {
        try {
            codeSnippetService.deleteAll();
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "All data cleared successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
    
    /**
     * Clear all data and start fresh (for new repository setup)
     */
    @PostMapping("/clear-and-start-fresh")
    public ResponseEntity<Map<String, String>> clearAndStartFresh() {
        try {
            // Clear embeddings first
            embeddingService.clearAllEmbeddings();
            
            // Then clear code snippets from database
            codeSnippetService.clearAllAndStartFresh();
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "All data cleared successfully. Ready for new repositories.");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
    
    /**
     * Get detailed statistics about current data
     */
    @GetMapping("/detailed-stats")
    public ResponseEntity<Map<String, Object>> getDetailedStats() {
        try {
            Map<String, Object> stats = new HashMap<>();
            
            // Basic counts
            stats.put("totalSnippets", codeSnippetService.count());
            
            // Get language distribution
            Map<String, Long> languageStats = new HashMap<>();
            for (ProgrammingLanguage lang : ProgrammingLanguage.values()) {
                long count = codeSnippetService.countByLanguage(lang);
                if (count > 0) {
                    languageStats.put(lang.getDisplayName(), count);
                }
            }
            stats.put("languageDistribution", languageStats);
            
            // Get repository distribution
            List<CodeSnippet> allSnippets = codeSnippetService.findAll();
            Map<String, Long> repoStats = new HashMap<>();
            for (CodeSnippet snippet : allSnippets) {
                String repoUrl = snippet.getRepositoryUrl();
                if (repoUrl != null) {
                    repoStats.put(repoUrl, repoStats.getOrDefault(repoUrl, 0L) + 1);
                }
            }
            stats.put("repositoryDistribution", repoStats);
            
            return ResponseEntity.ok(stats);
            
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
}