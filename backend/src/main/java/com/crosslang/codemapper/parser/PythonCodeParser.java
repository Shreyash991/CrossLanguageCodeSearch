package com.crosslang.codemapper.parser;

import com.crosslang.codemapper.model.CodeSnippet;
import com.crosslang.codemapper.model.ProgrammingLanguage;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class PythonCodeParser implements CodeParser {
    
    // Patterns for Python parsing
    private static final Pattern FUNCTION_PATTERN = Pattern.compile(
        "^(\\s*)def\\s+([a-zA-Z_][a-zA-Z0-9_]*)\\s*\\([^)]*\\)\\s*:", 
        Pattern.MULTILINE
    );
    
    private static final Pattern CLASS_PATTERN = Pattern.compile(
        "^(\\s*)class\\s+([a-zA-Z_][a-zA-Z0-9_]*)\\s*(?:\\([^)]*\\))?\\s*:", 
        Pattern.MULTILINE
    );
    
    private static final Pattern IMPORT_PATTERN = Pattern.compile(
        "^\\s*(?:from\\s+[a-zA-Z0-9_.]+\\s+)?import\\s+[a-zA-Z0-9_.,\\s*]+", 
        Pattern.MULTILINE
    );
    
    @Override
    public List<CodeSnippet> parseFile(String filePath, String content) {
        List<CodeSnippet> snippets = new ArrayList<>();
        String fileName = extractFileName(filePath);
        
        try {
            // Extract functions
            snippets.addAll(extractFunctions(fileName, filePath, content));
            
            // Extract classes
            snippets.addAll(extractClasses(fileName, filePath, content));
            
        } catch (Exception e) {
            // Fallback to simple parsing
            CodeSnippet snippet = new CodeSnippet(fileName, filePath, 
                ProgrammingLanguage.PYTHON, content, "Unknown");
            snippet.setDescription("Python file parsed with fallback method");
            snippets.add(snippet);
        }
        
        return snippets;
    }
    
    @Override
    public ProgrammingLanguage getSupportedLanguage() {
        return ProgrammingLanguage.PYTHON;
    }
    
    @Override
    public boolean canParse(String fileName) {
        return fileName.toLowerCase().endsWith(".py");
    }
    
    @Override
    public List<String> extractFunctionSignatures(String content) {
        List<String> signatures = new ArrayList<>();
        Matcher matcher = FUNCTION_PATTERN.matcher(content);
        
        while (matcher.find()) {
            String[] lines = content.split("\\n");
            int lineIndex = content.substring(0, matcher.start()).split("\\n").length - 1;
            
            if (lineIndex < lines.length) {
                signatures.add(lines[lineIndex].trim());
            }
        }
        
        return signatures;
    }
    
    @Override
    public List<String> extractClassDefinitions(String content) {
        List<String> classes = new ArrayList<>();
        Matcher matcher = CLASS_PATTERN.matcher(content);
        
        while (matcher.find()) {
            classes.add(matcher.group(2)); // Class name
        }
        
        return classes;
    }
    
    @Override
    public List<String> extractImports(String content) {
        List<String> imports = new ArrayList<>();
        Matcher matcher = IMPORT_PATTERN.matcher(content);
        
        while (matcher.find()) {
            imports.add(matcher.group().trim());
        }
        
        return imports;
    }
    
    @Override
    public String generateDescription(String content) {
        // Look for module docstring
        String[] lines = content.split("\\n");
        boolean inDocstring = false;
        StringBuilder docstring = new StringBuilder();
        
        for (String line : lines) {
            String trimmed = line.trim();
            
            if (trimmed.startsWith("\"\"\"") || trimmed.startsWith("'''")) {
                if (inDocstring) {
                    // End of docstring
                    break;
                } else {
                    // Start of docstring
                    inDocstring = true;
                    docstring.append(trimmed.replaceFirst("^[\"']{3}", ""));
                }
            } else if (inDocstring) {
                docstring.append(" ").append(trimmed);
            }
        }
        
        String result = docstring.toString().trim();
        return result.isEmpty() ? "Python code snippet" : result;
    }
    
    private List<CodeSnippet> extractFunctions(String fileName, String filePath, String content) {
        List<CodeSnippet> functions = new ArrayList<>();
        Matcher matcher = FUNCTION_PATTERN.matcher(content);
        String[] lines = content.split("\\n");
        
        while (matcher.find()) {
            try {
                String functionName = matcher.group(2);
                int startLine = content.substring(0, matcher.start()).split("\\n").length;
                int indentLevel = matcher.group(1).length();
                
                // Find the end of the function
                int endLine = findFunctionEnd(lines, startLine - 1, indentLevel);
                
                if (endLine > startLine) {
                    StringBuilder functionContent = new StringBuilder();
                    for (int i = startLine - 1; i < endLine && i < lines.length; i++) {
                        functionContent.append(lines[i]).append("\n");
                    }
                    
                    CodeSnippet snippet = new CodeSnippet(fileName, filePath, 
                        ProgrammingLanguage.PYTHON, functionContent.toString(), functionName);
                    snippet.setStartLine(startLine);
                    snippet.setEndLine(endLine);
                    
                    // Look for docstring
                    String description = extractFunctionDocstring(lines, startLine - 1);
                    snippet.setDescription(description);
                    
                    functions.add(snippet);
                }
            } catch (Exception e) {
                // Skip this function if parsing fails
            }
        }
        
        return functions;
    }
    
    private List<CodeSnippet> extractClasses(String fileName, String filePath, String content) {
        List<CodeSnippet> classes = new ArrayList<>();
        Matcher matcher = CLASS_PATTERN.matcher(content);
        String[] lines = content.split("\\n");
        
        while (matcher.find()) {
            try {
                String className = matcher.group(2);
                int startLine = content.substring(0, matcher.start()).split("\\n").length;
                int indentLevel = matcher.group(1).length();
                
                // Find the end of the class
                int endLine = findClassEnd(lines, startLine - 1, indentLevel);
                
                if (endLine > startLine) {
                    StringBuilder classContent = new StringBuilder();
                    for (int i = startLine - 1; i < endLine && i < lines.length; i++) {
                        classContent.append(lines[i]).append("\n");
                    }
                    
                    CodeSnippet snippet = new CodeSnippet(fileName, filePath, 
                        ProgrammingLanguage.PYTHON, classContent.toString(), className);
                    snippet.setStartLine(startLine);
                    snippet.setEndLine(endLine);
                    
                    // Look for docstring
                    String description = extractClassDocstring(lines, startLine - 1);
                    snippet.setDescription(description);
                    
                    classes.add(snippet);
                }
            } catch (Exception e) {
                // Skip this class if parsing fails
            }
        }
        
        return classes;
    }
    
    private int findFunctionEnd(String[] lines, int startLine, int indentLevel) {
        int currentLine = startLine + 1;
        
        while (currentLine < lines.length) {
            String line = lines[currentLine];
            
            if (line.trim().isEmpty()) {
                currentLine++;
                continue;
            }
            
            int lineIndent = getIndentLevel(line);
            if (lineIndent <= indentLevel && !line.trim().isEmpty()) {
                break;
            }
            
            currentLine++;
        }
        
        return currentLine;
    }
    
    private int findClassEnd(String[] lines, int startLine, int indentLevel) {
        return findFunctionEnd(lines, startLine, indentLevel); // Same logic
    }
    
    private int getIndentLevel(String line) {
        int indent = 0;
        for (char c : line.toCharArray()) {
            if (c == ' ') {
                indent++;
            } else if (c == '\t') {
                indent += 4; // Assume tab = 4 spaces
            } else {
                break;
            }
        }
        return indent;
    }
    
    private String extractFunctionDocstring(String[] lines, int startLine) {
        // Look for docstring in the next few lines after function definition
        for (int i = startLine + 1; i < Math.min(startLine + 5, lines.length); i++) {
            String line = lines[i].trim();
            if (line.startsWith("\"\"\"") || line.startsWith("'''")) {
                return extractDocstring(lines, i);
            }
        }
        return "Python function";
    }
    
    private String extractClassDocstring(String[] lines, int startLine) {
        // Look for docstring in the next few lines after class definition
        for (int i = startLine + 1; i < Math.min(startLine + 5, lines.length); i++) {
            String line = lines[i].trim();
            if (line.startsWith("\"\"\"") || line.startsWith("'''")) {
                return extractDocstring(lines, i);
            }
        }
        return "Python class";
    }
    
    private String extractDocstring(String[] lines, int startLine) {
        String startMarker = lines[startLine].trim().substring(0, 3);
        StringBuilder docstring = new StringBuilder();
        
        String firstLine = lines[startLine].trim().substring(3);
        if (firstLine.endsWith(startMarker)) {
            // Single line docstring
            return firstLine.substring(0, firstLine.length() - 3);
        }
        
        docstring.append(firstLine);
        
        for (int i = startLine + 1; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.endsWith(startMarker)) {
                docstring.append(" ").append(line.substring(0, line.length() - 3));
                break;
            }
            docstring.append(" ").append(line);
        }
        
        return docstring.toString().trim();
    }
    
    private String extractFileName(String filePath) {
        return filePath.substring(filePath.lastIndexOf('/') + 1);
    }
}