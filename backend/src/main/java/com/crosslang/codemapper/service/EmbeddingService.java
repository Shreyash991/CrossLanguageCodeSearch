package com.crosslang.codemapper.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.crosslang.codemapper.config.ClearableInMemoryEmbeddingStore;
import com.crosslang.codemapper.model.CodeSnippet;
import com.crosslang.codemapper.model.ProgrammingLanguage;
import com.crosslang.codemapper.model.SearchRequest;
import com.crosslang.codemapper.model.SearchResult;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingStore;
import io.qdrant.client.QdrantClient;

@Service
public class EmbeddingService {
    
    @Autowired
    private EmbeddingModel embeddingModel;
    
    @Autowired
    private EmbeddingStore<TextSegment> embeddingStore;
    
    @Autowired(required = false) // Optional because might use in-memory store
    private QdrantClient qdrantClient;
    
    @Autowired(required = false) // Optional because might use in-memory store
    private QdrantInitializationService qdrantInitService;
    
    @Value("${qdrant.collection-name:code-snippets}")
    private String qdrantCollectionName;
    
    @Autowired
    private CodeSnippetService codeSnippetService;
    
    @Autowired
    private ExplanationService explanationService;
    
    public String storeCodeEmbedding(CodeSnippet codeSnippet) {
        try {
            // Create enhanced text for embedding
            String embeddingText = createEmbeddingText(codeSnippet);
            
            // Check if text is too long for embedding model
            if (isTextTooLong(embeddingText)) {
                // Chunk the content and store multiple embeddings
                return storeChunkedCodeEmbedding(codeSnippet);
            }
            
            // Generate embedding
            Embedding embedding = embeddingModel.embed(embeddingText).content();
            
            // Create text segment with metadata for better retrieval
            TextSegment textSegment = TextSegment.from(embeddingText);
            
            // Store in vector database
            String embeddingId = embeddingStore.add(embedding, textSegment);
            
            
            // Update code snippet with embedding ID
            codeSnippet.setEmbeddingId(embeddingId);
            codeSnippetService.saveCodeSnippet(codeSnippet);
            
            return embeddingId;
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to store code embedding: " + e.getMessage(), e);
        }
    }
    
    public List<SearchResult> searchSimilarCode(SearchRequest request) {
        try {
            String enhancedQuery = expandSearchQuery(request.getQuery());
            
            // Generate embedding for enhanced search query
            Embedding queryEmbedding = embeddingModel.embed(enhancedQuery).content();
            
            int searchLimit = Math.max(request.getMaxResults(), 50);
            
            // Search for similar embeddings
            List<EmbeddingMatch<TextSegment>> matches = embeddingStore.findRelevant(
                queryEmbedding,
                searchLimit,
                request.getSimilarityThreshold()
            );
            
            System.out.println("   Found " + matches.size() + " vector matches from embedding store");
            
            // Debug: show top match scores
            if (!matches.isEmpty()) {
                System.out.println("   Top match scores:");
                for (int i = 0; i < Math.min(10, matches.size()); i++) {
                    System.out.println("      #" + (i+1) + ": " + String.format("%.3f (%.0f%%)", matches.get(i).score(), matches.get(i).score() * 100));
                }
            } else {
                System.out.println("   ⚠️ WARNING: Vector store returned 0 matches!");
                System.out.println("   This might indicate embeddings weren't stored properly in the vector store.");
            }
            
            List<SearchResult> allResults = matches.stream()
                .map(match -> {
                    CodeSnippet snippet = findCodeSnippetByEmbeddingId(match.embeddingId());
                    if (snippet == null || !matchesLanguageFilter(snippet, request)) {
                        return null;
                    }
                    SearchResult result = new SearchResult(snippet, match.score());
                    String explanation = explanationService.generateExplanation(request.getQuery(), snippet);
                    result.setExplanation(explanation);
                    return result;
                })
                .filter(result -> result != null)
                .collect(Collectors.toList());
            
            return applyLanguageDiversityBoost(allResults, request.getMaxResults());
                
        } catch (Exception e) {
            throw new RuntimeException("Failed to search similar code: " + e.getMessage(), e);
        }
    }
    
    /**
     * Expand search query to improve matching by adding related terms
     * e.g., "visitor pattern" -> "visitor pattern visitor code logic traverser ast"
     */
    private String expandSearchQuery(String originalQuery) {
        String lowerQuery = originalQuery.toLowerCase();
        StringBuilder expandedQuery = new StringBuilder(originalQuery);
        
        // Expand visitor pattern queries
        if (lowerQuery.contains("visitor")) {
            expandedQuery.append(" visitor pattern visitor code logic traverser ast tree-traversal");
        }
        
        // Expand parser/compiler queries
        if (lowerQuery.contains("parser") || lowerQuery.contains("parse")) {
            expandedQuery.append(" parsing syntax-analysis tokenizer lexer ast");
        }
        
        // Expand traverser queries
        if (lowerQuery.contains("traverse") || lowerQuery.contains("walk")) {
            expandedQuery.append(" tree-traversal visitor pattern ast-visitor node-walker");
        }
        
        // Expand AST queries
        if (lowerQuery.contains("ast") || lowerQuery.contains("syntax tree")) {
            expandedQuery.append(" abstract-syntax-tree ast parser compiler transformation");
        }
        
        // Expand "where is" or "find" queries - focus on implementation
        if (lowerQuery.matches(".*(where|find|locate|show me).*")) {
            expandedQuery.append(" implementation logic function definition");
        }
        
        // Expand JWT queries
        if (lowerQuery.contains("jwt") || lowerQuery.contains("token")) {
            expandedQuery.append(" jwt authentication token validation signing verification");
        }
        
        // Expand comparison queries
        if (lowerQuery.contains("compare") || lowerQuery.contains("across")) {
            expandedQuery.append(" cross-language comparison implementation examples");
        }
        
        return expandedQuery.toString().trim();
    }
    
    /**
     * Create enhanced text for embedding that includes context
     * Optimized to capture code patterns, structure, and semantic meaning
     */
    private String createEmbeddingText(CodeSnippet codeSnippet) {
        StringBuilder text = new StringBuilder();
        String content = codeSnippet.getContent();
        
        // Add programming language prominently
        text.append("Programming Language: ").append(codeSnippet.getLanguage().getDisplayName()).append("\n");
        
        // Add file type and purpose context
        text.append("File Type: Implementation Code\n");
        
        // Add repository context if available
        if (codeSnippet.getRepositoryUrl() != null && !codeSnippet.getRepositoryUrl().isEmpty()) {
            text.append("Repository: ").append(codeSnippet.getRepositoryUrl()).append("\n");
        }
        
        // Add file path for better context
        text.append("File Path: ").append(codeSnippet.getFilePath()).append("\n");
        
        // Add file name for better matching
        text.append("File Name: ").append(codeSnippet.getFileName()).append("\n");
        
        // Add function/class name if available
        if (codeSnippet.getFunctionName() != null && !codeSnippet.getFunctionName().isEmpty()) {
            text.append("Function/Class Name: ").append(codeSnippet.getFunctionName()).append("\n");
            
            // Extract and add human-readable name interpretation
            String readableName = extractReadableFunctionName(codeSnippet.getFunctionName());
            if (!readableName.equals(codeSnippet.getFunctionName())) {
                text.append("Readable Name: ").append(readableName).append("\n");
            }
        }
        
        // Add description if available
        if (codeSnippet.getDescription() != null && !codeSnippet.getDescription().isEmpty()) {
            text.append("Description: ").append(codeSnippet.getDescription()).append("\n");
        }
        
        // Detect and add code structure patterns
        String codePatterns = detectCodePatterns(content);
        if (!codePatterns.isEmpty()) {
            text.append("Code Patterns: ").append(codePatterns).append("\n");
        }
        
        // Add semantic keywords based on content analysis
        text.append("Purpose Keywords: ");
        text.append(extractSemanticKeywords(codeSnippet)).append("\n");
        
        // Add contextual hints based on code structure
        String structuralHints = extractStructuralHints(content, codeSnippet.getFunctionName());
        if (!structuralHints.isEmpty()) {
            text.append("Code Structure: ").append(structuralHints).append("\n");
        }
        
        // Add the actual code with clear delimiter
        text.append("\n=== CODE IMPLEMENTATION ===\n");
        text.append(content);
        
        return text.toString();
    }
    
    /**
     * Extract human-readable interpretation of function/class names
     * e.g., "traverser" -> "traverser function", "TokenParser" -> "token parser class"
     */
    private String extractReadableFunctionName(String functionName) {
        if (functionName == null || functionName.isEmpty()) {
            return functionName;
        }
        
        // Convert camelCase/PascalCase to readable words
        String readable = functionName
            .replaceAll("([A-Z])", " $1")  // Add space before capitals
            .replaceAll("([a-z])([A-Z])", "$1 $2")  // Add space between camelCase
            .replaceAll("_", " ")  // Replace underscores with spaces
            .toLowerCase()
            .trim();
        
        return readable;
    }
    
    /**
     * Detect common code patterns (visitor, factory, builder, etc.)
     */
    private String detectCodePatterns(String content) {
        List<String> patterns = new ArrayList<>();
        String lowerContent = content.toLowerCase();
        
        // Detect visitor pattern
        if (lowerContent.contains("visitor") && lowerContent.contains("accept")) {
            patterns.add("visitor-pattern");
        }
        
        // Detect iterator pattern
        if (lowerContent.contains("iterator") || (lowerContent.contains("next") && lowerContent.contains("hasnext"))) {
            patterns.add("iterator-pattern");
        }
        
        // Detect builder pattern
        if (lowerContent.contains("builder") || lowerContent.contains(".build()")) {
            patterns.add("builder-pattern");
        }
        
        // Detect traversal patterns
        if ((lowerContent.contains("traverse") || lowerContent.contains("walk")) && 
            lowerContent.contains("node")) {
            patterns.add("tree-traversal");
        }
        
        // Detect state machine
        if (lowerContent.contains("state") && (lowerContent.contains("switch") || lowerContent.contains("case"))) {
            patterns.add("state-machine");
        }
        
        return String.join(", ", patterns);
    }
    
    /**
     * Extract structural hints from code (function definitions, class structures, etc.)
     */
    private String extractStructuralHints(String content, String functionName) {
        List<String> hints = new ArrayList<>();
        String lowerContent = content.toLowerCase();
        
        // Detect if it's a main entry point
        if (lowerContent.contains("function " + (functionName != null ? functionName.toLowerCase() : "")) && 
            lowerContent.contains("return")) {
            hints.add("implements-logic");
        }
        
        // Detect if it defines nested functions
        if (content.split("function").length > 2 || content.split("\\bdef\\b").length > 2) {
            hints.add("contains-nested-functions");
        }
        
        // Detect if it's a helper/utility function
        if (functionName != null && (functionName.toLowerCase().contains("helper") || 
            functionName.toLowerCase().contains("util"))) {
            hints.add("utility-function");
        }
        
        // Detect if it handles callbacks or visitors
        if (lowerContent.contains("callback") || lowerContent.contains("visitor") || 
            lowerContent.contains("handler")) {
            hints.add("callback-handler");
        }
        
        // Detect if it's a loop/iteration heavy function
        long loopCount = content.split("\\b(for|while|foreach)\\b").length - 1;
        if (loopCount >= 2) {
            hints.add("iteration-heavy");
        }
        
        // Detect if it's a transformation function
        if (lowerContent.contains("transform") || lowerContent.contains("map") || 
            lowerContent.contains("convert")) {
            hints.add("transformation-logic");
        }
        
        return String.join(", ", hints);
    }
    
    /**
     * Extract semantic keywords from code to improve search relevance
     * Enhanced to recognize code patterns and architectural concepts
     */
    private String extractSemanticKeywords(CodeSnippet snippet) {
        List<String> keywords = new ArrayList<>();
        String content = snippet.getContent().toLowerCase();
        String functionName = snippet.getFunctionName() != null ? 
            snippet.getFunctionName().toLowerCase() : "";
        String fileName = snippet.getFileName() != null ? 
            snippet.getFileName().toLowerCase() : "";
        
        // Compiler/Parser/AST related keywords (for queries like "visitor pattern", "traverser", "parser")
        if (content.contains("visitor") || functionName.contains("visitor") || 
            content.contains("traverse") || functionName.contains("traverse")) {
            keywords.add("visitor-pattern");
            keywords.add("tree-traversal");
            keywords.add("ast-visitor");
        }
        if (content.contains("parser") || functionName.contains("parse") || fileName.contains("parser")) {
            keywords.add("parsing");
            keywords.add("syntax-analysis");
        }
        if (content.contains("ast") || content.contains("abstract syntax tree") || 
            content.contains("syntax tree")) {
            keywords.add("ast");
            keywords.add("syntax-tree");
        }
        if (content.contains("tokenize") || content.contains("lexer") || functionName.contains("token")) {
            keywords.add("tokenization");
            keywords.add("lexical-analysis");
        }
        if (content.contains("compiler") || content.contains("transpiler")) {
            keywords.add("compiler");
            keywords.add("code-generation");
        }
        if (content.contains("transform") && (content.contains("ast") || content.contains("tree"))) {
            keywords.add("ast-transformation");
            keywords.add("code-transformation");
        }
        
        // Design patterns
        if (content.contains("factory") || functionName.contains("factory")) {
            keywords.add("factory-pattern");
        }
        if (content.contains("singleton") || functionName.contains("singleton")) {
            keywords.add("singleton-pattern");
        }
        if (content.contains("observer") || functionName.contains("observer")) {
            keywords.add("observer-pattern");
        }
        if (content.contains("strategy") || functionName.contains("strategy")) {
            keywords.add("strategy-pattern");
        }
        
        // JWT/Auth related keywords
        if (content.contains("jwt") || content.contains("token") || functionName.contains("jwt")) {
            keywords.add("jwt");
            keywords.add("authentication");
            keywords.add("token");
        }
        if (content.contains("sign") && (content.contains("jwt") || content.contains("token"))) {
            keywords.add("jwt-signing");
            keywords.add("token-creation");
        }
        if (content.contains("verify") && (content.contains("jwt") || content.contains("token"))) {
            keywords.add("jwt-verification");
            keywords.add("token-validation");
        }
        if (content.contains("parse") && content.contains("token")) {
            keywords.add("token-parsing");
        }
        if (content.contains("claims")) {
            keywords.add("jwt-claims");
        }
        if (content.contains("algorithm") || content.contains("hs256") || 
            content.contains("rs256") || content.contains("es256")) {
            keywords.add("jwt-algorithms");
            keywords.add("cryptography");
        }
        
        // HTTP/API related
        if (content.contains("http") || content.contains("request") || content.contains("response")) {
            keywords.add("http");
            keywords.add("api");
        }
        if (content.contains("rest") || content.contains("restful")) {
            keywords.add("rest-api");
        }
        if (content.contains("graphql")) {
            keywords.add("graphql");
        }
        
        // Database related
        if (content.contains("database") || content.contains("query") || 
            content.contains("select") || content.contains("insert")) {
            keywords.add("database");
        }
        if (content.contains("sql") || content.contains("mysql") || content.contains("postgres")) {
            keywords.add("sql");
        }
        if (content.contains("mongodb") || content.contains("nosql")) {
            keywords.add("nosql");
        }
        
        // Error handling
        if (content.contains("error") || content.contains("exception") || 
            content.contains("try") || content.contains("catch")) {
            keywords.add("error-handling");
        }
        
        // Validation
        if (content.contains("validate") || content.contains("validation")) {
            keywords.add("validation");
        }
        
        // Security
        if (content.contains("encrypt") || content.contains("decrypt") || 
            content.contains("hash") || content.contains("secret")) {
            keywords.add("security");
        }
        
        // Async/Concurrency
        if (content.contains("async") || content.contains("await") || 
            content.contains("promise") || content.contains("future")) {
            keywords.add("asynchronous");
        }
        if (content.contains("thread") || content.contains("concurrent") || 
            content.contains("parallel")) {
            keywords.add("concurrency");
        }
        
        // Testing
        if (content.contains("test") || content.contains("assert") || 
            content.contains("mock") || content.contains("expect")) {
            keywords.add("testing");
            keywords.add("unit-test");
        }
        
        return keywords.isEmpty() ? "general" : String.join(", ", keywords);
    }
    
    /**
     * Apply language diversity boost to ensure balanced cross-language results
     * This helps queries like "compare JWT across languages" get results from multiple languages
     */
    private List<SearchResult> applyLanguageDiversityBoost(List<SearchResult> allResults, int maxResults) {
        if (allResults.isEmpty() || allResults.size() <= maxResults) {
            return allResults;
        }
        
        // Count unique languages in results
        List<ProgrammingLanguage> languages = allResults.stream()
            .map(r -> r.getCodeSnippet().getLanguage())
            .distinct()
            .collect(Collectors.toList());
        
        int uniqueLanguageCount = languages.size();
        
        System.out.println("   📊 Diversity boost: " + uniqueLanguageCount + " unique languages found");
        
        // If only one language, just return top results
        if (uniqueLanguageCount == 1) {
            return allResults.stream().limit(maxResults).collect(Collectors.toList());
        }
        
        // Group results by language
        Map<ProgrammingLanguage, List<SearchResult>> byLanguage = allResults.stream()
            .collect(Collectors.groupingBy(r -> r.getCodeSnippet().getLanguage()));
        
        // Calculate how many results per language (aim for balanced distribution)
        int resultsPerLanguage = Math.max(1, maxResults / uniqueLanguageCount);
        
        List<SearchResult> diverseResults = new ArrayList<>();
        
        // First pass: Get top N results from each language
        for (ProgrammingLanguage lang : languages) {
            List<SearchResult> langResults = byLanguage.get(lang);
            int takeCount = Math.min(resultsPerLanguage, langResults.size());
            diverseResults.addAll(langResults.subList(0, takeCount));
            System.out.println("   - Adding " + takeCount + " results from " + lang.getDisplayName());
        }
        
        // Second pass: Fill remaining slots with highest-scoring results
        if (diverseResults.size() < maxResults) {
            allResults.stream()
                .filter(r -> !diverseResults.contains(r))
                .limit(maxResults - diverseResults.size())
                .forEach(diverseResults::add);
        }
        
        // Sort by relevance score
        diverseResults.sort((a, b) -> Double.compare(b.getSimilarityScore(), a.getSimilarityScore()));
        
        // Limit to maxResults
        return diverseResults.stream().limit(maxResults).collect(Collectors.toList());
    }
    
    /**
     * Find code snippet by embedding ID
     */
    private CodeSnippet findCodeSnippetByEmbeddingId(String embeddingId) {
        return codeSnippetService.findByEmbeddingId(embeddingId);
    }
    
    /**
     * Check if code snippet matches language filter
     */
    private boolean matchesLanguageFilter(CodeSnippet snippet, SearchRequest request) {
        if (request.getLanguages() == null || request.getLanguages().isEmpty()) {
            return true;
        }
        return request.getLanguages().contains(snippet.getLanguage());
    }
    
    /**
     * Batch store multiple code snippets
     */
    public void batchStoreEmbeddings(List<CodeSnippet> codeSnippets) {
        for (CodeSnippet snippet : codeSnippets) {
            try {
                storeCodeEmbedding(snippet);
            } catch (Exception e) {
                // Log error but continue with other snippets
                System.err.println("Failed to store embedding for: " + 
                    snippet.getFileName() + " - " + e.getMessage());
            }
        }
    }
    
    /**
     * Check if text is too long for embedding model (OpenAI limit is ~8192 tokens)
     * Rough estimate: 1 token = ~4 characters
     */
    private boolean isTextTooLong(String text) {
        return text.length() > 30000; // Conservative limit to stay under 8192 tokens
    }
    
    /**
     * Store chunked code embedding when content is too large
     */
    private String storeChunkedCodeEmbedding(CodeSnippet codeSnippet) {
        try {
            List<String> chunks = chunkCodeContent(codeSnippet);
            String mainEmbeddingId = null;
            
            for (int i = 0; i < chunks.size(); i++) {
                // Create a new snippet for each chunk
                CodeSnippet chunkSnippet = new CodeSnippet(
                    codeSnippet.getFileName() + "_chunk_" + (i + 1),
                    codeSnippet.getFilePath(),
                    codeSnippet.getLanguage(),
                    chunks.get(i),
                    codeSnippet.getFunctionName() + "_part_" + (i + 1)
                );
                chunkSnippet.setDescription(codeSnippet.getDescription() + " (Part " + (i + 1) + ")");
                chunkSnippet.setRepositoryUrl(codeSnippet.getRepositoryUrl());
                
                // Create embedding text for chunk
                String chunkEmbeddingText = createEmbeddingText(chunkSnippet);
                
                // Generate embedding
                Embedding embedding = embeddingModel.embed(chunkEmbeddingText).content();
                
                // Create text segment
                TextSegment textSegment = TextSegment.from(chunkEmbeddingText);
                
                // Store in vector database
                String embeddingId = embeddingStore.add(embedding, textSegment);
                
                // Save chunk snippet
                chunkSnippet.setEmbeddingId(embeddingId);
                codeSnippetService.saveCodeSnippet(chunkSnippet);
                
                // Use first chunk's embedding ID as main ID
                if (mainEmbeddingId == null) {
                    mainEmbeddingId = embeddingId;
                }
            }
            
            return mainEmbeddingId;
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to store chunked code embedding: " + e.getMessage(), e);
        }
    }
    
    /**
     * Chunk code content into smaller pieces
     */
    private List<String> chunkCodeContent(CodeSnippet codeSnippet) {
        List<String> chunks = new ArrayList<>();
        String content = codeSnippet.getContent();
        
        // Split by lines to maintain code structure
        String[] lines = content.split("\n");
        
        StringBuilder currentChunk = new StringBuilder();
        int currentChunkSize = 0;
        int maxChunkSize = 25000; // Conservative limit for embedding
        
        for (String line : lines) {
            // If adding this line would exceed the limit, start a new chunk
            if (currentChunkSize + line.length() > maxChunkSize && currentChunk.length() > 0) {
                chunks.add(currentChunk.toString());
                currentChunk = new StringBuilder();
                currentChunkSize = 0;
            }
            
            currentChunk.append(line).append("\n");
            currentChunkSize += line.length() + 1;
        }
        
        // Add the last chunk if it has content
        if (currentChunk.length() > 0) {
            chunks.add(currentChunk.toString());
        }
        
        // If no chunks were created, add the original content
        if (chunks.isEmpty()) {
            chunks.add(content);
        }
        
        return chunks;
    }
    
    /**
     * Delete embeddings for code snippets by repository URL
     */
    public void deleteEmbeddingsByRepositoryUrl(String repositoryUrl) {
        try {
            List<CodeSnippet> snippets = codeSnippetService.findByRepositoryUrl(repositoryUrl);
            for (CodeSnippet snippet : snippets) {
                if (snippet.getEmbeddingId() != null) {
                    try {
                        // Note: LangChain4j EmbeddingStore doesn't have a delete method by default
                        // This is a limitation of the current vector store interface
                        // In production, you might need to use Qdrant's direct API for deletion
                        System.out.println("Would delete embedding: " + snippet.getEmbeddingId());
                    } catch (Exception e) {
                        System.err.println("Failed to delete embedding " + snippet.getEmbeddingId() + ": " + e.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to delete embeddings by repository URL: " + e.getMessage());
        }
    }
    
    /**
     * Clear all embeddings (for fresh start)
     */
    public void clearAllEmbeddings() {
        try {
            if (embeddingStore instanceof ClearableInMemoryEmbeddingStore) {
                ((ClearableInMemoryEmbeddingStore) embeddingStore).clear();
                System.out.println("✅ Successfully cleared all embeddings from in-memory store");
            } else if (qdrantClient != null && qdrantInitService != null) {
                // For Qdrant, delete and recreate the collection for a complete clean
                System.out.println("🗑️  Clearing Qdrant collection: " + qdrantCollectionName);
                
                try {
                    // Delete and recreate the collection using the initialization service
                    qdrantInitService.recreateCollection();
                    System.out.println("   ✅ Qdrant collection recreated successfully");
                    
                } catch (Exception qdrantError) {
                    System.err.println("   ⚠️  Failed to recreate Qdrant collection: " + qdrantError.getMessage());
                    System.err.println("   Continuing with database clear...");
                }
                
                // Also clear the database to keep them in sync
                codeSnippetService.deleteAll();
                System.out.println("   ✅ Database cleared");
                
                System.out.println("✅ All embeddings and data cleared successfully");
            } else {
                // Fallback: just clear database if no Qdrant client available
                System.out.println("⚠️  No Qdrant client available - clearing database only");
                codeSnippetService.deleteAll();
                System.out.println("✅ Database cleared");
            }
        } catch (Exception e) {
            System.err.println("❌ Failed to clear all embeddings: " + e.getMessage());
            e.printStackTrace();
        }
    }

}