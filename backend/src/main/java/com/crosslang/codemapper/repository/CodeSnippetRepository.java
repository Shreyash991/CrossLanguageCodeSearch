package com.crosslang.codemapper.repository;

import com.crosslang.codemapper.model.CodeSnippet;
import com.crosslang.codemapper.model.ProgrammingLanguage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CodeSnippetRepository extends JpaRepository<CodeSnippet, Long> {
    
    /**
     * Find code snippet by embedding ID
     */
    CodeSnippet findByEmbeddingId(String embeddingId);
    
    /**
     * Check if embedding ID exists
     */
    boolean existsByEmbeddingId(String embeddingId);
    
    /**
     * Find code snippets by programming language
     */
    List<CodeSnippet> findByLanguage(ProgrammingLanguage language);
    
    /**
     * Count code snippets by language
     */
    long countByLanguage(ProgrammingLanguage language);
    
    /**
     * Find code snippets by file name (case insensitive partial match)
     */
    List<CodeSnippet> findByFileNameContainingIgnoreCase(String fileName);
    
    /**
     * Find code snippets by function name (case insensitive partial match)
     */
    List<CodeSnippet> findByFunctionNameContainingIgnoreCase(String functionName);
    
    /**
     * Find code snippets by file path
     */
    List<CodeSnippet> findByFilePathContainingIgnoreCase(String filePath);
    
    /**
     * Count code snippets by file path
     */
    long countByFilePathContainingIgnoreCase(String filePath);
    
    /**
     * Count code snippets by file name pattern
     */
    long countByFileNameContainingIgnoreCase(String fileNamePattern);
    
    /**
     * Find code snippets by multiple languages
     */
    List<CodeSnippet> findByLanguageIn(List<ProgrammingLanguage> languages);
    
    /**
     * Search code snippets by content (case insensitive)
     */
    @Query("SELECT c FROM CodeSnippet c WHERE LOWER(c.content) LIKE LOWER(CONCAT('%', :content, '%'))")
    List<CodeSnippet> findByContentContaining(@Param("content") String content);
    
    /**
     * Find code snippets by description
     */
    List<CodeSnippet> findByDescriptionContainingIgnoreCase(String description);
    
    /**
     * Find all code snippets ordered by creation date
     */
    List<CodeSnippet> findAllByOrderByCreatedAtDesc();
    
    /**
     * Find recent code snippets by language
     */
    @Query("SELECT c FROM CodeSnippet c WHERE c.language = :language ORDER BY c.createdAt DESC")
    List<CodeSnippet> findRecentByLanguage(@Param("language") ProgrammingLanguage language);
    
    /**
     * Get statistics by language
     */
    @Query("SELECT c.language, COUNT(c) FROM CodeSnippet c GROUP BY c.language")
    List<Object[]> getLanguageStatistics();
    
    /**
     * Count code snippets by repository URL
     */
    long countByRepositoryUrl(String repositoryUrl);
    
    /**
     * Find code snippets by repository URL
     */
    List<CodeSnippet> findByRepositoryUrl(String repositoryUrl);
}