package com.crosslang.codemapper.model;

import java.util.List;

public class SearchRequest {
    
    private String query;
    private List<ProgrammingLanguage> languages;
    private String repositoryName;
    private int maxResults = 10;
    private double similarityThreshold = 0.0; // 0.0 = no threshold, return all matches sorted by relevance
    
    // Constructors
    public SearchRequest() {}
    
    public SearchRequest(String query) {
        this.query = query;
    }
    
    // Getters and Setters
    public String getQuery() {
        return query;
    }
    
    public void setQuery(String query) {
        this.query = query;
    }
    
    public List<ProgrammingLanguage> getLanguages() {
        return languages;
    }
    
    public void setLanguages(List<ProgrammingLanguage> languages) {
        this.languages = languages;
    }
    
    public String getRepositoryName() {
        return repositoryName;
    }
    
    public void setRepositoryName(String repositoryName) {
        this.repositoryName = repositoryName;
    }
    
    public int getMaxResults() {
        return maxResults;
    }
    
    public void setMaxResults(int maxResults) {
        this.maxResults = maxResults;
    }
    
    public double getSimilarityThreshold() {
        return similarityThreshold;
    }
    
    public void setSimilarityThreshold(double similarityThreshold) {
        this.similarityThreshold = similarityThreshold;
    }
}