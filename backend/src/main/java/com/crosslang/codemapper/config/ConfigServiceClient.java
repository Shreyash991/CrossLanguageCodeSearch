package com.crosslang.codemapper.config;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import jakarta.annotation.PostConstruct;

@Service
public class ConfigServiceClient {

    @Value("${config.service.url:http://config-service:8083}")
    private String configServiceUrl;

    private final RestTemplate restTemplate;
    private Map<String, String> cachedConfig = new HashMap<>();
    private boolean configServiceAvailable = false;

    public ConfigServiceClient() {
        this.restTemplate = new RestTemplate();
    }

    @PostConstruct
    public void initialize() {
        try {
            // Test connection to config service
            testConfigServiceConnection();
            
            if (configServiceAvailable) {
                // Load initial configuration
                loadConfiguration();
            } else {
            }
        } catch (Exception e) {
            configServiceAvailable = false;
        }
    }

    public String getOpenAiModel() {
        return getConfigValue("openai/model", "gpt-3.5-turbo");
    }

    public String getOpenAiEmbeddingModel() {
        return getConfigValue("openai/embedding-model", "text-embedding-3-small");
    }

    public int getQdrantVectorSize() {
        String value = getConfigValue("qdrant/vector-size", "1536");
        return Integer.parseInt(value);
    }

    public String getQdrantCollectionName() {
        return getConfigValue("qdrant/collection-name", "code-snippets");
    }

    public int getSearchMaxResults() {
        String value = getConfigValue("search/max-results", "10");
        return Integer.parseInt(value);
    }

    public double getSearchSimilarityThreshold() {
        String value = getConfigValue("search/similarity-threshold", "0.0");
        return Double.parseDouble(value);
    }

    /**
     * Get all OpenAI configuration
     */
    public Map<String, Object> getOpenAiConfig() {
        if (configServiceAvailable) {
            try {
                @SuppressWarnings("unchecked")
                Map<String, Object> response = restTemplate.getForObject(
                    configServiceUrl + "/config/openai", Map.class);
                return response != null ? response : getFallbackOpenAiConfig();
            } catch (RestClientException e) {
                System.err.println("Failed to fetch OpenAI config: " + e.getMessage());
                configServiceAvailable = false;
            }
        }
        return getFallbackOpenAiConfig();
    }

    /**
     * Get all Qdrant configuration
     */
    public Map<String, Object> getQdrantConfig() {
        if (configServiceAvailable) {
            try {
                @SuppressWarnings("unchecked")
                Map<String, Object> response = restTemplate.getForObject(
                    configServiceUrl + "/config/qdrant", Map.class);
                return response != null ? response : getFallbackQdrantConfig();
            } catch (RestClientException e) {
                System.err.println("Failed to fetch Qdrant config: " + e.getMessage());
                configServiceAvailable = false;
            }
        }
        return getFallbackQdrantConfig();
    }

    /**
     * Refresh configuration from the config service
     */
    public void refreshConfiguration() {
        if (configServiceAvailable) {
            loadConfiguration();
        }
    }

    /**
     * Check if configuration service is available
     */
    public boolean isConfigServiceAvailable() {
        return configServiceAvailable;
    }

    /**
     * Get configuration value with fallback
     */
    private String getConfigValue(String key, String defaultValue) {
        // First check cache
        if (cachedConfig.containsKey(key)) {
            return cachedConfig.get(key);
        }

        // Try to fetch from config service
        if (configServiceAvailable) {
            try {
                @SuppressWarnings("unchecked")
                Map<String, Object> response = restTemplate.getForObject(
                    configServiceUrl + "/config/parameter/" + key, Map.class);
                
                if (response != null && Boolean.TRUE.equals(response.get("found"))) {
                    String value = (String) response.get("value");
                    cachedConfig.put(key, value); // Cache the value
                    return value;
                }
            } catch (RestClientException e) {
                configServiceAvailable = false;
            }
        }

        // Return default value
        cachedConfig.put(key, defaultValue);
        return defaultValue;
    }

    /**
     * Test connection to configuration service
     */
    private void testConfigServiceConnection() {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.getForObject(
                configServiceUrl + "/config/health", Map.class);
            
            configServiceAvailable = response != null && "UP".equals(response.get("status"));
        } catch (Exception e) {
            configServiceAvailable = false;
        }
    }

    /**
     * Load initial configuration from config service
     */
    private void loadConfiguration() {
        if (!configServiceAvailable) return;

        try {
            // Load all parameters
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.getForObject(
                configServiceUrl + "/config/parameters", Map.class);
            
            if (response != null) {
                @SuppressWarnings("unchecked")
                Map<String, String> parameters = (Map<String, String>) response.get("parameters");
                if (parameters != null) {
                    cachedConfig.putAll(parameters);
                }
            }
        } catch (RestClientException e) {
            configServiceAvailable = false;
        }
    }

    private Map<String, Object> getFallbackOpenAiConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("model", "gpt-3.5-turbo");
        config.put("embeddingModel", "text-embedding-3-small");
        config.put("source", "Fallback");
        return config;
    }

    private Map<String, Object> getFallbackQdrantConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("vectorSize", "1536");
        config.put("collectionName", "code-snippets");
        config.put("source", "Fallback");
        return config;
    }
}
