package com.crosslang.codemapper.config;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * A clearable in-memory embedding store that extends InMemoryEmbeddingStore
 * with the ability to clear all embeddings
 */
public class ClearableInMemoryEmbeddingStore implements EmbeddingStore<TextSegment> {
    
    private InMemoryEmbeddingStore<TextSegment> delegateStore;
    
    public ClearableInMemoryEmbeddingStore() {
        this.delegateStore = new InMemoryEmbeddingStore<>();
    }
    
    @Override
    public String add(Embedding embedding) {
        return delegateStore.add(embedding);
    }
    
    public void add(String id, Embedding embedding) {
        delegateStore.add(id, embedding);
    }
    
    @Override
    public String add(Embedding embedding, TextSegment textSegment) {
        return delegateStore.add(embedding, textSegment);
    }
    
    public void add(String id, Embedding embedding, TextSegment textSegment) {
        delegateStore.add(id, embedding, textSegment);
    }
    
    @Override
    public List<String> addAll(List<Embedding> embeddings) {
        return delegateStore.addAll(embeddings);
    }
    
    @Override
    public List<String> addAll(List<Embedding> embeddings, List<TextSegment> textSegments) {
        return delegateStore.addAll(embeddings, textSegments);
    }
    
    @Override
    public List<EmbeddingMatch<TextSegment>> findRelevant(Embedding referenceEmbedding, int maxResults) {
        return delegateStore.findRelevant(referenceEmbedding, maxResults);
    }
    
    @Override
    public List<EmbeddingMatch<TextSegment>> findRelevant(Embedding referenceEmbedding, int maxResults, double minScore) {
        return delegateStore.findRelevant(referenceEmbedding, maxResults, minScore);
    }
    
    /**
     * Clear all embeddings from the store
     */
    public void clear() {
        // Replace the delegate with a new empty store
        this.delegateStore = new InMemoryEmbeddingStore<>();
        System.out.println("Cleared all embeddings from in-memory store");
    }
    
    /**
     * Get the number of embeddings in the store
     */
    public int size() {
        // Note: InMemoryEmbeddingStore doesn't have a size method by default
        // This is a rough implementation
        try {
            List<EmbeddingMatch<TextSegment>> all = delegateStore.findRelevant(
                Embedding.from(new float[384]), // dummy embedding
                Integer.MAX_VALUE, 
                0.0 // minimum score of 0 to get all
            );
            return all.size();
        } catch (Exception e) {
            return 0;
        }
    }
}