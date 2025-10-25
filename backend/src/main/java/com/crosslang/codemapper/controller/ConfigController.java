package com.crosslang.codemapper.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.crosslang.codemapper.config.ConfigServiceClient;

/**
 * Configuration Controller for the main backend service
 * 
 * Exposes configuration endpoints that fetch data from the Configuration Service
 */
@RestController
@RequestMapping("/config")
@CrossOrigin(origins = "*")
public class ConfigController {

    @Autowired
    private ConfigServiceClient configServiceClient;

    /**
     * Get all configuration information
     * GET /config
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllConfig() {
        Map<String, Object> config = new HashMap<>();
        
        config.put("openai", configServiceClient.getOpenAiConfig());
        config.put("qdrant", configServiceClient.getQdrantConfig());
        config.put("search", Map.of(
            "maxResults", configServiceClient.getSearchMaxResults(),
            "similarityThreshold", configServiceClient.getSearchSimilarityThreshold()
        ));
        config.put("configServiceAvailable", configServiceClient.isConfigServiceAvailable());
        
        return ResponseEntity.ok(config);
    }

    /**
     * Get OpenAI configuration
     * GET /config/openai
     */
    @GetMapping("/openai")
    public ResponseEntity<Map<String, Object>> getOpenAiConfig() {
        return ResponseEntity.ok(configServiceClient.getOpenAiConfig());
    }

    /**
     * Get Qdrant configuration
     * GET /config/qdrant
     */
    @GetMapping("/qdrant")
    public ResponseEntity<Map<String, Object>> getQdrantConfig() {
        return ResponseEntity.ok(configServiceClient.getQdrantConfig());
    }

    /**
     * Refresh configuration from config service
     * POST /config/refresh
     */
    @PostMapping("/refresh")
    public ResponseEntity<Map<String, Object>> refreshConfig() {
        configServiceClient.refreshConfiguration();
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Configuration refreshed");
        response.put("configServiceAvailable", configServiceClient.isConfigServiceAvailable());
        response.put("timestamp", System.currentTimeMillis());
        
        return ResponseEntity.ok(response);
    }

    /**
     * Get configuration service status
     * GET /config/status
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getConfigStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("configServiceAvailable", configServiceClient.isConfigServiceAvailable());
        status.put("service", "Code Mapper Backend");
        status.put("timestamp", System.currentTimeMillis());
        
        return ResponseEntity.ok(status);
    }
}
