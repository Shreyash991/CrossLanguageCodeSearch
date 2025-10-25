package com.crosslang.codemapper.model;

public class SearchResult {
    
    private CodeSnippet codeSnippet;
    private double similarityScore;
    private String explanation;
    private String crossLanguageMapping;
    
    // Constructors
    public SearchResult() {}
    
    public SearchResult(CodeSnippet codeSnippet, double similarityScore) {
        this.codeSnippet = codeSnippet;
        this.similarityScore = similarityScore;
    }
    
    public SearchResult(CodeSnippet codeSnippet, double similarityScore, 
                       String explanation, String crossLanguageMapping) {
        this.codeSnippet = codeSnippet;
        this.similarityScore = similarityScore;
        this.explanation = explanation;
        this.crossLanguageMapping = crossLanguageMapping;
    }
    
    // Getters and Setters
    public CodeSnippet getCodeSnippet() {
        return codeSnippet;
    }
    
    public void setCodeSnippet(CodeSnippet codeSnippet) {
        this.codeSnippet = codeSnippet;
    }
    
    public double getSimilarityScore() {
        return similarityScore;
    }
    
    public void setSimilarityScore(double similarityScore) {
        this.similarityScore = similarityScore;
    }
    
    public String getExplanation() {
        return explanation;
    }
    
    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }
    
    public String getCrossLanguageMapping() {
        return crossLanguageMapping;
    }
    
    public void setCrossLanguageMapping(String crossLanguageMapping) {
        this.crossLanguageMapping = crossLanguageMapping;
    }
}