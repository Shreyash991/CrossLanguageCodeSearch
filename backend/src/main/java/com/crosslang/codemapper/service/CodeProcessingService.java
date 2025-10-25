package com.crosslang.codemapper.service;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveInputStream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.crosslang.codemapper.model.CodeSnippet;
import com.crosslang.codemapper.model.ProgrammingLanguage;
import com.crosslang.codemapper.parser.CodeParser;

@Service
public class CodeProcessingService {
    
    @Autowired
    private List<CodeParser> codeParsers;
    
    /**
     * Process multiple uploaded files
     */
    public List<CodeSnippet> processFiles(MultipartFile[] files) throws IOException {
        List<CodeSnippet> allSnippets = new ArrayList<>();
        
        for (MultipartFile file : files) {
            if (file.isEmpty()) continue;
            
            String fileName = file.getOriginalFilename();
            if (fileName == null) continue;
            
            String content = new String(file.getBytes(), StandardCharsets.UTF_8);
            List<CodeSnippet> snippets = parseCodeFile(fileName, fileName, content);
            allSnippets.addAll(snippets);
        }
        
        return allSnippets;
    }
    
    /**
     * Process a repository ZIP file
     */
    public List<CodeSnippet> processRepository(MultipartFile repositoryFile) throws IOException {
        List<CodeSnippet> allSnippets = new ArrayList<>();
        
        try (ZipArchiveInputStream zipStream = new ZipArchiveInputStream(
                new ByteArrayInputStream(repositoryFile.getBytes()))) {
            
            ZipArchiveEntry entry;
            while ((entry = zipStream.getNextZipEntry()) != null) {
                if (entry.isDirectory()) continue;
                
                String fileName = entry.getName();
                if (!isCodeFile(fileName)) continue;
                
                // Read file content
                byte[] buffer = new byte[(int) entry.getSize()];
                int bytesRead = 0;
                int totalBytesRead = 0;
                
                while (totalBytesRead < buffer.length && 
                       (bytesRead = zipStream.read(buffer, totalBytesRead, 
                                                 buffer.length - totalBytesRead)) != -1) {
                    totalBytesRead += bytesRead;
                }
                
                String content = new String(buffer, StandardCharsets.UTF_8);
                List<CodeSnippet> snippets = parseCodeFile(fileName, fileName, content);
                allSnippets.addAll(snippets);
            }
        }
        
        return allSnippets;
    }
    
    /**
     * Parse a single code file
     */
    private List<CodeSnippet> parseCodeFile(String fileName, String filePath, String content) {
        // Find appropriate parser
        CodeParser parser = findParserForFile(fileName);
        
        if (parser != null) {
            return parser.parseFile(filePath, content);
        } else {
            // Create generic snippet if no specific parser found
            List<CodeSnippet> snippets = new ArrayList<>();
            ProgrammingLanguage language = ProgrammingLanguage.fromFileName(fileName);
            
            CodeSnippet snippet = new CodeSnippet(fileName, filePath, language, content, "Unknown");
            snippet.setDescription("Code file without specific parser");
            snippets.add(snippet);
            
            return snippets;
        }
    }
    
    /**
     * Find appropriate parser for file
     */
    private CodeParser findParserForFile(String fileName) {
        return codeParsers.stream()
            .filter(parser -> parser.canParse(fileName))
            .findFirst()
            .orElse(null);
    }
    
    /**
     * Process GitHub repository by cloning and analyzing code
     */
    public List<CodeSnippet> processGitHubRepository(String repositoryUrl, String language) throws IOException {
        List<CodeSnippet> allSnippets = new ArrayList<>();
        
        try {
            // Clone repository to temporary directory
            java.nio.file.Path tempDir = java.nio.file.Files.createTempDirectory("git-repo-");
            Process gitClone = new ProcessBuilder(
                "git", "clone", "--depth", "1", repositoryUrl, tempDir.toString()
            ).start();
            
            // Wait for git clone to complete
            int exitCode = gitClone.waitFor();
            if (exitCode != 0) {
                throw new IOException("Failed to clone repository: " + repositoryUrl);
            }
            
            // Process all code files in the cloned repository
            allSnippets = processDirectoryRecursively(tempDir);
            
            // Clean up temporary directory
            deleteDirectoryRecursively(tempDir);
            
        } catch (Exception e) {
            throw new IOException("Error processing GitHub repository: " + e.getMessage(), e);
        }
        
        return allSnippets;
    }
    
    /**
     * Process directory recursively to find code files
     */
    private List<CodeSnippet> processDirectoryRecursively(java.nio.file.Path directory) throws IOException {
        List<CodeSnippet> allSnippets = new ArrayList<>();
        
        java.nio.file.Files.walk(directory)
            .filter(java.nio.file.Files::isRegularFile)
            .filter(path -> isCodeFile(path.getFileName().toString()))
            .filter(path -> !path.toString().contains(".git")) // Skip .git directory
            .filter(path -> !path.toString().contains("node_modules")) // Skip node_modules
            .filter(path -> !path.toString().contains("target")) // Skip Maven target
            .filter(path -> !path.toString().contains("build")) // Skip build directories
            .filter(path -> !isTestFile(path.toString())) // Skip test files
            .filter(this::isFileSizeAcceptable) // Skip very large files
            .forEach(path -> {
                try {
                    String content = java.nio.file.Files.readString(path, StandardCharsets.UTF_8);
                    String fileName = path.getFileName().toString();
                    String relativePath = directory.relativize(path).toString();
                    
                    // Skip files with extremely long content (likely generated or binary)
                    if (content.length() > 500000) { // 500KB limit
                        System.out.println("Skipping large file: " + relativePath + " (size: " + content.length() + ")");
                        return;
                    }
                    
                    List<CodeSnippet> snippets = parseCodeFile(fileName, relativePath, content);
                    allSnippets.addAll(snippets);
                } catch (IOException e) {
                    System.err.println("Error processing file: " + path + " - " + e.getMessage());
                }
            });
        
        return allSnippets;
    }
    
    /**
     * Delete directory recursively
     */
    private void deleteDirectoryRecursively(java.nio.file.Path directory) {
        try {
            java.nio.file.Files.walk(directory)
                .sorted(java.util.Comparator.reverseOrder())
                .forEach(path -> {
                    try {
                        java.nio.file.Files.delete(path);
                    } catch (IOException e) {
                        System.err.println("Error deleting: " + path);
                    }
                });
        } catch (IOException e) {
            System.err.println("Error walking directory for deletion: " + e.getMessage());
        }
    }
    
    /**
     * Check if file is a code file
     */
    private boolean isCodeFile(String fileName) {
        String lowerName = fileName.toLowerCase();
        return lowerName.endsWith(".java") ||
               lowerName.endsWith(".py") ||
               lowerName.endsWith(".go") ||
               lowerName.endsWith(".js") ||
               lowerName.endsWith(".ts") ||
               lowerName.endsWith(".cpp") ||
               lowerName.endsWith(".c") ||
               lowerName.endsWith(".cs") ||
               lowerName.endsWith(".php") ||
               lowerName.endsWith(".rb") ||
               lowerName.endsWith(".swift") ||
               lowerName.endsWith(".kt") ||
               lowerName.endsWith(".kts");
    }
    
    /**
     * Check if file size is acceptable for processing
     */
    private boolean isFileSizeAcceptable(java.nio.file.Path path) {
        try {
            long fileSize = java.nio.file.Files.size(path);
            return fileSize < 1000000; // 1MB limit
        } catch (IOException e) {
            return false;
        }
    }
    
    /**
     * Check if file is a test file (should be skipped for better search quality)
     */
    private boolean isTestFile(String filePath) {
        String lowerPath = filePath.toLowerCase();
        
        // Common test file patterns
        return lowerPath.contains("/test/") ||
               lowerPath.contains("\\test\\") ||
               lowerPath.contains("/tests/") ||
               lowerPath.contains("\\tests\\") ||
               lowerPath.endsWith("_test.go") ||
               lowerPath.endsWith("_test.js") ||
               lowerPath.endsWith("_test.ts") ||
               lowerPath.endsWith(".test.js") ||
               lowerPath.endsWith(".test.ts") ||
               lowerPath.endsWith(".test.jsx") ||
               lowerPath.endsWith(".test.tsx") ||
               lowerPath.endsWith(".spec.js") ||
               lowerPath.endsWith(".spec.ts") ||
               lowerPath.endsWith("Test.java") ||
               lowerPath.endsWith("Tests.java") ||
               lowerPath.contains("test-utils") ||
               lowerPath.contains("test_utils") ||
               lowerPath.endsWith("_spec.rb") ||
               lowerPath.endsWith("test.py") ||
               lowerPath.endsWith("tests.py");
    }
}