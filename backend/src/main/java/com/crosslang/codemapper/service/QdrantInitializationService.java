package com.crosslang.codemapper.service;

import java.util.concurrent.ExecutionException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.qdrant.client.QdrantClient;
import io.qdrant.client.grpc.Collections.CollectionOperationResponse;
import io.qdrant.client.grpc.Collections.Distance;
import io.qdrant.client.grpc.Collections.VectorParams;
import jakarta.annotation.PostConstruct;

@Service
public class QdrantInitializationService {
    
    @Autowired
    private QdrantClient qdrantClient;
    
    @Value("${qdrant.collection-name:code-snippets}")
    private String collectionName;
    
    @Value("${qdrant.vector-size:1536}")
    private int vectorSize; // text-embedding-3-small uses 1536 dimensions
    
    @PostConstruct
    public void initializeQdrantCollection() {
        try {
            // Check if collection exists
            boolean collectionExists = checkCollectionExists();
            
            if (!collectionExists) {
                createCollection();
            } else {
            }
            
        } catch (Exception e) {
            // Fallback to in-memory store
        }
    }
    
    private boolean checkCollectionExists() {
        try {
            qdrantClient.listCollectionsAsync().get();
            // Try to get collection info
            qdrantClient.getCollectionInfoAsync(collectionName).get();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    private void createCollection() throws ExecutionException, InterruptedException {
        VectorParams vectorParams = VectorParams.newBuilder()
                .setSize(vectorSize)
                .setDistance(Distance.Cosine)
                .build();
        
        CollectionOperationResponse response = qdrantClient.createCollectionAsync(
                collectionName,
                vectorParams
        ).get();
        
        if (!response.getResult()) {
            throw new RuntimeException("Failed to create Qdrant collection");
        }
    }
    
    public void recreateCollection() throws ExecutionException, InterruptedException {
        try {
            qdrantClient.deleteCollectionAsync(collectionName).get();
        } catch (Exception e) {
            // Collection might not exist
        }
        createCollection();
    }
}

