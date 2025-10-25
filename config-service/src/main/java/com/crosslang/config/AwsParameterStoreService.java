package com.crosslang.config;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.ssm.SsmClient;
import software.amazon.awssdk.services.ssm.model.GetParameterRequest;
import software.amazon.awssdk.services.ssm.model.GetParameterResponse;
import software.amazon.awssdk.services.ssm.model.GetParametersByPathRequest;
import software.amazon.awssdk.services.ssm.model.GetParametersByPathResponse;
import software.amazon.awssdk.services.ssm.model.Parameter;
import software.amazon.awssdk.services.ssm.model.ParameterNotFoundException;
import software.amazon.awssdk.services.ssm.model.ParameterType;
import software.amazon.awssdk.services.ssm.model.PutParameterRequest;

@Service
public class AwsParameterStoreService {

    @Value("${aws.region:us-east-1}")
    private String awsRegion;

    @Value("${aws.parameter-store.prefix:/cross-lang-mapper}")
    private String parameterPrefix;

    private SsmClient ssmClient;

    private volatile boolean parametersInitialized = false;

    @PostConstruct
    public void initializeAwsClient() {
        try {
            this.ssmClient = SsmClient.builder()
                    .region(Region.of(awsRegion))
                    .credentialsProvider(DefaultCredentialsProvider.create())
                    .build();
            
            initializeDefaultParameters();
            parametersInitialized = true;
            
        } catch (Exception e) {
            this.ssmClient = null;
            parametersInitialized = true;
        }
    }

    private void waitForInitialization() {
        while (!parametersInitialized) {
            try {
                Thread.sleep(100); // Wait 100ms
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public Optional<String> getParameter(String parameterName) {
        // Wait for initialization to complete
        waitForInitialization();
        
        if (ssmClient == null) {
            return getFallbackParameter(parameterName);
        }

        try {
            String fullParameterName = parameterPrefix + "/" + parameterName;
            
            GetParameterRequest request = GetParameterRequest.builder()
                    .name(fullParameterName)
                    .withDecryption(true) // Decrypt SecureString parameters
                    .build();

            GetParameterResponse response = ssmClient.getParameter(request);
            return Optional.of(response.parameter().value());
            
        } catch (ParameterNotFoundException e) {
            return getFallbackParameter(parameterName);
        } catch (Exception e) {
            return getFallbackParameter(parameterName);
        }
    }

    public Map<String, String> getParametersByPath(String path) {
        Map<String, String> parameters = new HashMap<>();
        
        if (ssmClient == null) {
            return getFallbackParameters(path);
        }

        try {
            String fullPath = parameterPrefix + "/" + path;
            
            GetParametersByPathRequest request = GetParametersByPathRequest.builder()
                    .path(fullPath)
                    .recursive(true)
                    .withDecryption(true)
                    .build();

            GetParametersByPathResponse response = ssmClient.getParametersByPath(request);
            
            for (Parameter parameter : response.parameters()) {
                String key = parameter.name().replace(parameterPrefix + "/", "");
                parameters.put(key, parameter.value());
            }
            
        } catch (Exception e) {
            return getFallbackParameters(path);
        }

        return parameters;
    }

    public boolean setParameter(String parameterName, String value, boolean isSecure) {
        if (ssmClient == null) {
            return false;
        }

        try {
            String fullParameterName = parameterPrefix + "/" + parameterName;
            
            PutParameterRequest request = PutParameterRequest.builder()
                    .name(fullParameterName)
                    .value(value)
                    .type(isSecure ? ParameterType.SECURE_STRING : ParameterType.STRING)
                    .overwrite(true)
                    .description("Cross-Language Code Mapper configuration parameter")
                    .build();

            ssmClient.putParameter(request);
            return true;
            
        } catch (Exception e) {
            return false;
        }
    }

    private void initializeDefaultParameters() {
        if (ssmClient == null) return;
        Map<String, String> defaultParams = Map.of(
            "openai/model", "gpt-3.5-turbo",
            "openai/embedding-model", "text-embedding-3-small",
            "qdrant/vector-size", "1536",
            "qdrant/collection-name", "code-snippets",
            "search/max-results", "10",
            "search/similarity-threshold", "0.0"
        );

        defaultParams.forEach((key, value) -> {
            if (!parameterExistsInAws(key)) {
                setParameter(key, value, false);
            }
        });
    }

    private boolean parameterExistsInAws(String parameterName) {
        if (ssmClient == null) return false;

        try {
            String fullParameterName = parameterPrefix + "/" + parameterName;
            GetParameterRequest request = GetParameterRequest.builder()
                    .name(fullParameterName)
                    .withDecryption(true)
                    .build();

            ssmClient.getParameter(request);
            return true;
            
        } catch (ParameterNotFoundException e) {
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    private Optional<String> getFallbackParameter(String parameterName) {
        Map<String, String> fallbackParams = Map.of(
            "openai/model", "gpt-3.5-turbo",
            "openai/embedding-model", "text-embedding-3-small",
            "qdrant/vector-size", "1536",
            "qdrant/collection-name", "code-snippets",
            "search/max-results", "10",
            "search/similarity-threshold", "0.0"
        );

        return Optional.ofNullable(fallbackParams.get(parameterName));
    }

    private Map<String, String> getFallbackParameters(String path) {
        Map<String, String> allParams = Map.of(
            "openai/model", "gpt-3.5-turbo",
            "openai/embedding-model", "text-embedding-3-small",
            "qdrant/vector-size", "1536",
            "qdrant/collection-name", "code-snippets",
            "search/max-results", "10",
            "search/similarity-threshold", "0.0"
        );

        Map<String, String> filteredParams = new HashMap<>();
        allParams.entrySet().stream()
            .filter(entry -> entry.getKey().startsWith(path))
            .forEach(entry -> filteredParams.put(entry.getKey(), entry.getValue()));

        return filteredParams;
    }

    public boolean isAwsAvailable() {
        return ssmClient != null;
    }
}
