package com.crosslang.codemapper.model;

public enum ProgrammingLanguage {
    JAVA("java", ".java"),
    PYTHON("python", ".py"),
    GO("go", ".go"),
    JAVASCRIPT("javascript", ".js"),
    TYPESCRIPT("typescript", ".ts"),
    RUBY("ruby", ".rb"),
    SWIFT("swift", ".swift"),
    KOTLIN("kotlin", ".kt"),
    OTHER("other", "");
    
    private final String displayName;
    private final String fileExtension;
    
    ProgrammingLanguage(String displayName, String fileExtension) {
        this.displayName = displayName;
        this.fileExtension = fileExtension;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getFileExtension() {
        return fileExtension;
    }
    
    public static ProgrammingLanguage fromFileExtension(String extension) {
        for (ProgrammingLanguage lang : values()) {
            if (lang.getFileExtension().equalsIgnoreCase(extension)) {
                return lang;
            }
        }
        return OTHER;
    }
    
    public static ProgrammingLanguage fromFileName(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return OTHER;
        }
        
        String extension = fileName.substring(fileName.lastIndexOf("."));
        return fromFileExtension(extension);
    }
    
    public static ProgrammingLanguage fromDisplayName(String displayName) {
        if (displayName == null) {
            return OTHER;
        }
        
        for (ProgrammingLanguage lang : values()) {
            if (lang.getDisplayName().equalsIgnoreCase(displayName.toLowerCase())) {
                return lang;
            }
        }
        return OTHER;
    }
}