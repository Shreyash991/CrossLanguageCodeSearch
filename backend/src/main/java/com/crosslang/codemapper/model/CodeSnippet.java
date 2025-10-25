package com.crosslang.codemapper.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "code_snippets")
public class CodeSnippet {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String fileName;
    
    @Column(nullable = false)
    private String filePath;
    
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ProgrammingLanguage language;
    
    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;
    
    @Column(nullable = false)
    private String functionName;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "start_line")
    private Integer startLine;
    
    @Column(name = "end_line")
    private Integer endLine;
    
    @Column(name = "embedding_id")
    private String embeddingId;
    
    @Column(name = "repository_url")
    private String repositoryUrl;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // Constructors
    public CodeSnippet() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public CodeSnippet(String fileName, String filePath, ProgrammingLanguage language, 
                      String content, String functionName) {
        this();
        this.fileName = fileName;
        this.filePath = filePath;
        this.language = language;
        this.content = content;
        this.functionName = functionName;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getFileName() {
        return fileName;
    }
    
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
    
    public String getFilePath() {
        return filePath;
    }
    
    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }
    
    public ProgrammingLanguage getLanguage() {
        return language;
    }
    
    public void setLanguage(ProgrammingLanguage language) {
        this.language = language;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
        this.updatedAt = LocalDateTime.now();
    }
    
    public String getFunctionName() {
        return functionName;
    }
    
    public void setFunctionName(String functionName) {
        this.functionName = functionName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Integer getStartLine() {
        return startLine;
    }
    
    public void setStartLine(Integer startLine) {
        this.startLine = startLine;
    }
    
    public Integer getEndLine() {
        return endLine;
    }
    
    public void setEndLine(Integer endLine) {
        this.endLine = endLine;
    }
    
    public String getEmbeddingId() {
        return embeddingId;
    }
    
    public void setEmbeddingId(String embeddingId) {
        this.embeddingId = embeddingId;
    }
    
    public String getRepositoryUrl() {
        return repositoryUrl;
    }
    
    public void setRepositoryUrl(String repositoryUrl) {
        this.repositoryUrl = repositoryUrl;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}