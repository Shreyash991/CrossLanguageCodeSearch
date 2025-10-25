package com.crosslang.codemapper.model;

import com.fasterxml.jackson.annotation.JsonValue;
import com.fasterxml.jackson.annotation.JsonCreator;
import java.time.LocalDateTime;

public class Repository {
    
    private String id;
    private String url;
    private String name;
    private ProgrammingLanguage language;
    private RepositoryStatus status;
    private String branch;
    private LocalDateTime lastSync;
    private Integer codeSnippetCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public enum RepositoryStatus {
        PENDING("pending"),
        CONNECTED("connected"),
        ERROR("error");
        
        private final String value;
        
        RepositoryStatus(String value) {
            this.value = value;
        }
        
        @JsonValue
        public String getValue() {
            return value;
        }
        
        @JsonCreator
        public static RepositoryStatus fromValue(String value) {
            for (RepositoryStatus status : RepositoryStatus.values()) {
                if (status.value.equals(value)) {
                    return status;
                }
            }
            throw new IllegalArgumentException("Unknown status: " + value);
        }
        
        @Override
        public String toString() {
            return value;
        }
    }
    
    // Constructors
    public Repository() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.status = RepositoryStatus.PENDING;
    }
    
    public Repository(String url, String name, ProgrammingLanguage language) {
        this();
        this.url = url;
        this.name = name;
        this.language = language;
        this.id = generateId();
    }
    
    // Generate a simple ID based on current time and URL hash
    private String generateId() {
        return String.valueOf((url + System.currentTimeMillis()).hashCode());
    }
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getUrl() {
        return url;
    }
    
    public void setUrl(String url) {
        this.url = url;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public ProgrammingLanguage getLanguage() {
        return language;
    }
    
    public void setLanguage(ProgrammingLanguage language) {
        this.language = language;
    }
    
    public RepositoryStatus getStatus() {
        return status;
    }
    
    public void setStatus(RepositoryStatus status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }
    
    public String getBranch() {
        return branch;
    }
    
    public void setBranch(String branch) {
        this.branch = branch;
    }
    
    public LocalDateTime getLastSync() {
        return lastSync;
    }
    
    public void setLastSync(LocalDateTime lastSync) {
        this.lastSync = lastSync;
    }
    
    public Integer getCodeSnippetCount() {
        return codeSnippetCount;
    }
    
    public void setCodeSnippetCount(Integer codeSnippetCount) {
        this.codeSnippetCount = codeSnippetCount;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    @Override
    public String toString() {
        return "Repository{" +
                "id='" + id + '\'' +
                ", url='" + url + '\'' +
                ", name='" + name + '\'' +
                ", language=" + language +
                ", status=" + status +
                ", codeSnippetCount=" + codeSnippetCount +
                '}';
    }
}