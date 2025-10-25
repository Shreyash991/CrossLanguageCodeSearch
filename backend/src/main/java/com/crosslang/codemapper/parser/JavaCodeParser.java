package com.crosslang.codemapper.parser;

import com.crosslang.codemapper.model.CodeSnippet;
import com.crosslang.codemapper.model.ProgrammingLanguage;
import com.github.javaparser.JavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.ImportDeclaration;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class JavaCodeParser implements CodeParser {
    
    private final JavaParser javaParser;
    
    public JavaCodeParser() {
        this.javaParser = new JavaParser();
    }
    
    @Override
    public List<CodeSnippet> parseFile(String filePath, String content) {
        List<CodeSnippet> snippets = new ArrayList<>();
        
        try {
            Optional<CompilationUnit> parseResult = javaParser.parse(content).getResult();
            
            if (parseResult.isPresent()) {
                CompilationUnit cu = parseResult.get();
                
                // Extract methods
                cu.findAll(MethodDeclaration.class).forEach(method -> {
                    CodeSnippet snippet = createMethodSnippet(filePath, method);
                    if (snippet != null) {
                        snippets.add(snippet);
                    }
                });
                
                // Extract classes
                cu.findAll(ClassOrInterfaceDeclaration.class).forEach(clazz -> {
                    CodeSnippet snippet = createClassSnippet(filePath, clazz);
                    if (snippet != null) {
                        snippets.add(snippet);
                    }
                });
            }
            
        } catch (Exception e) {
            // Fallback to simple parsing if JavaParser fails
            snippets.addAll(parseWithFallback(filePath, content));
        }
        
        return snippets;
    }
    
    @Override
    public ProgrammingLanguage getSupportedLanguage() {
        return ProgrammingLanguage.JAVA;
    }
    
    @Override
    public boolean canParse(String fileName) {
        return fileName.toLowerCase().endsWith(".java");
    }
    
    @Override
    public List<String> extractFunctionSignatures(String content) {
        List<String> signatures = new ArrayList<>();
        
        try {
            Optional<CompilationUnit> parseResult = javaParser.parse(content).getResult();
            
            if (parseResult.isPresent()) {
                CompilationUnit cu = parseResult.get();
                
                cu.findAll(MethodDeclaration.class).forEach(method -> {
                    signatures.add(method.getDeclarationAsString());
                });
            }
        } catch (Exception e) {
            // Ignore parsing errors
        }
        
        return signatures;
    }
    
    @Override
    public List<String> extractClassDefinitions(String content) {
        List<String> classes = new ArrayList<>();
        
        try {
            Optional<CompilationUnit> parseResult = javaParser.parse(content).getResult();
            
            if (parseResult.isPresent()) {
                CompilationUnit cu = parseResult.get();
                
                cu.findAll(ClassOrInterfaceDeclaration.class).forEach(clazz -> {
                    classes.add(clazz.getNameAsString());
                });
            }
        } catch (Exception e) {
            // Ignore parsing errors
        }
        
        return classes;
    }
    
    @Override
    public List<String> extractImports(String content) {
        List<String> imports = new ArrayList<>();
        
        try {
            Optional<CompilationUnit> parseResult = javaParser.parse(content).getResult();
            
            if (parseResult.isPresent()) {
                CompilationUnit cu = parseResult.get();
                
                cu.findAll(ImportDeclaration.class).forEach(importDecl -> {
                    imports.add(importDecl.getNameAsString());
                });
            }
        } catch (Exception e) {
            // Ignore parsing errors
        }
        
        return imports;
    }
    
    @Override
    public String generateDescription(String content) {
        try {
            Optional<CompilationUnit> parseResult = javaParser.parse(content).getResult();
            
            if (parseResult.isPresent()) {
                CompilationUnit cu = parseResult.get();
                
                // Try to get Javadoc comments
                if (cu.getComment().isPresent()) {
                    return cu.getComment().get().getContent();
                }
                
                // Look for methods with comments
                Optional<MethodDeclaration> methodWithComment = cu.findAll(MethodDeclaration.class)
                    .stream()
                    .filter(method -> method.getComment().isPresent())
                    .findFirst();
                
                if (methodWithComment.isPresent()) {
                    return methodWithComment.get().getComment().get().getContent();
                }
            }
        } catch (Exception e) {
            // Ignore parsing errors
        }
        
        return "Java code snippet";
    }
    
    private CodeSnippet createMethodSnippet(String filePath, MethodDeclaration method) {
        try {
            String fileName = extractFileName(filePath);
            String methodContent = method.toString();
            String methodName = method.getNameAsString();
            
            CodeSnippet snippet = new CodeSnippet(fileName, filePath, 
                ProgrammingLanguage.JAVA, methodContent, methodName);
            
            // Set line numbers if available
            if (method.getBegin().isPresent()) {
                snippet.setStartLine(method.getBegin().get().line);
            }
            if (method.getEnd().isPresent()) {
                snippet.setEndLine(method.getEnd().get().line);
            }
            
            // Set description from Javadoc if available
            if (method.getComment().isPresent()) {
                snippet.setDescription(method.getComment().get().getContent());
            }
            
            return snippet;
        } catch (Exception e) {
            return null;
        }
    }
    
    private CodeSnippet createClassSnippet(String filePath, ClassOrInterfaceDeclaration clazz) {
        try {
            String fileName = extractFileName(filePath);
            String classContent = clazz.toString();
            String className = clazz.getNameAsString();
            
            CodeSnippet snippet = new CodeSnippet(fileName, filePath, 
                ProgrammingLanguage.JAVA, classContent, className);
            
            // Set line numbers if available
            if (clazz.getBegin().isPresent()) {
                snippet.setStartLine(clazz.getBegin().get().line);
            }
            if (clazz.getEnd().isPresent()) {
                snippet.setEndLine(clazz.getEnd().get().line);
            }
            
            // Set description from Javadoc if available
            if (clazz.getComment().isPresent()) {
                snippet.setDescription(clazz.getComment().get().getContent());
            }
            
            return snippet;
        } catch (Exception e) {
            return null;
        }
    }
    
    private List<CodeSnippet> parseWithFallback(String filePath, String content) {
        List<CodeSnippet> snippets = new ArrayList<>();
        String fileName = extractFileName(filePath);
        
        // Simple fallback: treat entire file as one snippet
        CodeSnippet snippet = new CodeSnippet(fileName, filePath, 
            ProgrammingLanguage.JAVA, content, "Unknown");
        snippet.setDescription("Java file parsed with fallback method");
        
        snippets.add(snippet);
        return snippets;
    }
    
    private String extractFileName(String filePath) {
        return filePath.substring(filePath.lastIndexOf('/') + 1);
    }
}