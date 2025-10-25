package com.crosslang.config;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/config")
@CrossOrigin(origins = "*")
public class ConfigController {

    @Autowired
    private AwsParameterStoreService parameterStoreService;

    @GetMapping("/parameter/{name}")
    public ResponseEntity<Map<String, Object>> getParameter(@PathVariable String name) {
        Optional<String> value = parameterStoreService.getParameter(name);
        
        Map<String, Object> response = new HashMap<>();
        response.put("parameter", name);
        response.put("value", value.orElse(null));
        response.put("found", value.isPresent());
        response.put("source", parameterStoreService.isAwsAvailable() ? "AWS Parameter Store" : "Fallback");
        
        return value.isPresent() 
            ? ResponseEntity.ok(response)
            : ResponseEntity.notFound().build();
    }

    @GetMapping("/parameters")
    public ResponseEntity<Map<String, Object>> getParametersByPath(
            @RequestParam(defaultValue = "") String path) {
        
        Map<String, String> parameters = parameterStoreService.getParametersByPath(path);
        
        Map<String, Object> response = new HashMap<>();
        response.put("path", path);
        response.put("parameters", parameters);
        response.put("count", parameters.size());
        response.put("source", parameterStoreService.isAwsAvailable() ? "AWS Parameter Store" : "Fallback");
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/openai")
    public ResponseEntity<Map<String, Object>> getOpenAiConfig() {
        Map<String, String> openaiParams = parameterStoreService.getParametersByPath("openai");
        
        Map<String, Object> response = new HashMap<>();
        response.put("model", openaiParams.get("openai/model"));
        response.put("embeddingModel", openaiParams.get("openai/embedding-model"));
        response.put("source", parameterStoreService.isAwsAvailable() ? "AWS Parameter Store" : "Fallback");
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/qdrant")
    public ResponseEntity<Map<String, Object>> getQdrantConfig() {
        Map<String, String> qdrantParams = parameterStoreService.getParametersByPath("qdrant");
        
        Map<String, Object> response = new HashMap<>();
        response.put("vectorSize", qdrantParams.get("qdrant/vector-size"));
        response.put("collectionName", qdrantParams.get("qdrant/collection-name"));
        response.put("source", parameterStoreService.isAwsAvailable() ? "AWS Parameter Store" : "Fallback");
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> getSearchConfig() {
        Map<String, String> searchParams = parameterStoreService.getParametersByPath("search");
        
        Map<String, Object> response = new HashMap<>();
        response.put("maxResults", searchParams.get("search/max-results"));
        response.put("similarityThreshold", searchParams.get("search/similarity-threshold"));
        response.put("source", parameterStoreService.isAwsAvailable() ? "AWS Parameter Store" : "Fallback");
        
        return ResponseEntity.ok(response);
    }

    @PutMapping("/parameter/{name}")
    public ResponseEntity<Map<String, Object>> updateParameter(
            @PathVariable String name,
            @RequestBody Map<String, Object> request) {
        
        String value = (String) request.get("value");
        boolean isSecure = (Boolean) request.getOrDefault("secure", false);
        
        boolean success = parameterStoreService.setParameter(name, value, isSecure);
        
        Map<String, Object> response = new HashMap<>();
        response.put("parameter", name);
        response.put("value", value);
        response.put("updated", success);
        response.put("message", success ? "Parameter updated successfully" : "Failed to update parameter");
        
        return success 
            ? ResponseEntity.ok(response)
            : ResponseEntity.internalServerError().body(response);
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("service", "Configuration Service");
        health.put("awsIntegration", parameterStoreService.isAwsAvailable());
        health.put("timestamp", System.currentTimeMillis());
        
        return ResponseEntity.ok(health);
    }

    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> info() {
        Map<String, Object> info = new HashMap<>();
        info.put("service", "AWS Configuration Service");
        info.put("version", "1.0.0");
        info.put("description", "Centralized configuration management with AWS Parameter Store");
        info.put("features", new String[]{
            "AWS Systems Manager Parameter Store Integration",
            "Centralized Configuration Management",
            "Environment-specific Configurations",
            "Secure Secrets Management",
            "Real-time Configuration Updates",
            "RESTful Configuration APIs"
        });
        info.put("awsIntegration", parameterStoreService.isAwsAvailable());
        
        return ResponseEntity.ok(info);
    }
}
