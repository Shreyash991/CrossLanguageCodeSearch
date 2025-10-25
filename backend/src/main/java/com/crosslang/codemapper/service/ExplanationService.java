package com.crosslang.codemapper.service;

import com.crosslang.codemapper.model.CodeSnippet;
import dev.langchain4j.model.chat.ChatLanguageModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ExplanationService {
    
    @Autowired
    private ChatLanguageModel chatLanguageModel;
    
    /**
     * Generate explanation for why a code snippet matches a search query
     */
    public String generateExplanation(String query, CodeSnippet codeSnippet) {
        try {
            String prompt = buildExplanationPrompt(query, codeSnippet);
            return chatLanguageModel.generate(prompt);
        } catch (Exception e) {
            return "Unable to generate explanation: " + e.getMessage();
        }
    }
    
    /**
     * Generate cross-language mapping explanation
     */
    public String generateCrossLanguageMapping(CodeSnippet sourceSnippet, CodeSnippet targetSnippet) {
        try {
            String prompt = buildMappingPrompt(sourceSnippet, targetSnippet);
            return chatLanguageModel.generate(prompt);
        } catch (Exception e) {
            return "Unable to generate cross-language mapping: " + e.getMessage();
        }
    }
    
    /**
     * Generate code similarity analysis
     */
    public String generateSimilarityAnalysis(String query, CodeSnippet snippet1, CodeSnippet snippet2) {
        try {
            String prompt = buildSimilarityPrompt(query, snippet1, snippet2);
            return chatLanguageModel.generate(prompt);
        } catch (Exception e) {
            return "Unable to generate similarity analysis: " + e.getMessage();
        }
    }
    
    /**
     * Build prompt for explaining code match
     */
    private String buildExplanationPrompt(String query, CodeSnippet codeSnippet) {
        return String.format("""
            You are a cross-language code intelligence expert. Explain why this code snippet matches the user's query.
            
            User Query: "%s"
            
            Code Snippet:
            Language: %s
            File: %s
            Function: %s
            Code:
            ```%s
            %s
            ```
            
            Provide a clear, concise explanation (2-3 sentences) of why this code is relevant to the query.
            Focus on the functional similarity and purpose rather than syntax differences.
            """, 
            query,
            codeSnippet.getLanguage().getDisplayName(),
            codeSnippet.getFileName(),
            codeSnippet.getFunctionName() != null ? codeSnippet.getFunctionName() : "N/A",
            codeSnippet.getLanguage().getDisplayName().toLowerCase(),
            codeSnippet.getContent()
        );
    }
    
    /**
     * Build prompt for cross-language mapping
     */
    private String buildMappingPrompt(CodeSnippet sourceSnippet, CodeSnippet targetSnippet) {
        return String.format("""
            You are a cross-language code expert. Compare these two code snippets and explain their relationship.
            
            Source Code (%s):
            File: %s
            Function: %s
            ```%s
            %s
            ```
            
            Target Code (%s):
            File: %s  
            Function: %s
            ```%s
            %s
            ```
            
            Explain:
            1. How these code snippets are functionally similar
            2. Key differences in implementation approach
            3. Language-specific patterns or idioms used
            4. Any architectural or design pattern differences
            
            Keep the explanation clear and focused on practical insights for developers.
            """,
            sourceSnippet.getLanguage().getDisplayName(),
            sourceSnippet.getFileName(),
            sourceSnippet.getFunctionName() != null ? sourceSnippet.getFunctionName() : "N/A",
            sourceSnippet.getLanguage().getDisplayName().toLowerCase(),
            sourceSnippet.getContent(),
            targetSnippet.getLanguage().getDisplayName(),
            targetSnippet.getFileName(),
            targetSnippet.getFunctionName() != null ? targetSnippet.getFunctionName() : "N/A",
            targetSnippet.getLanguage().getDisplayName().toLowerCase(),
            targetSnippet.getContent()
        );
    }
    
    /**
     * Build prompt for similarity analysis
     */
    private String buildSimilarityPrompt(String query, CodeSnippet snippet1, CodeSnippet snippet2) {
        return String.format("""
            Analyze the similarity between these two code snippets in the context of the query: "%s"
            
            Code 1 (%s - %s):
            ```%s
            %s
            ```
            
            Code 2 (%s - %s):
            ```%s
            %s
            ```
            
            Provide:
            1. Similarity score (0-100%%)
            2. Key similarities
            3. Important differences
            4. Which one better matches the query and why
            """,
            query,
            snippet1.getLanguage().getDisplayName(), snippet1.getFunctionName(),
            snippet1.getLanguage().getDisplayName().toLowerCase(), snippet1.getContent(),
            snippet2.getLanguage().getDisplayName(), snippet2.getFunctionName(),
            snippet2.getLanguage().getDisplayName().toLowerCase(), snippet2.getContent()
        );
    }
}