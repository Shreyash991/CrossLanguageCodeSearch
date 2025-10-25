package com.crosslang.codemapper.parser;

import com.crosslang.codemapper.model.CodeSnippet;
import com.crosslang.codemapper.model.ProgrammingLanguage;
import java.util.List;

/**
 * Interface for parsing code files and extracting meaningful code snippets
 */
public interface CodeParser {
    
    /**
     * Parse a code file and extract code snippets
     */
    List<CodeSnippet> parseFile(String filePath, String content);
    
    /**
     * Get the supported programming language
     */
    ProgrammingLanguage getSupportedLanguage();
    
    /**
     * Check if this parser can handle the given file
     */
    boolean canParse(String fileName);
    
    /**
     * Extract function/method signatures from code
     */
    List<String> extractFunctionSignatures(String content);
    
    /**
     * Extract class definitions from code
     */
    List<String> extractClassDefinitions(String content);
    
    /**
     * Extract import/include statements
     */
    List<String> extractImports(String content);
    
    /**
     * Generate a description for a code snippet
     */
    String generateDescription(String content);
}