package com.crosslang.codemapper;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CrossLanguageMapperApplication {

    public static void main(String[] args) {
        SpringApplication.run(CrossLanguageMapperApplication.class, args);
        System.out.println("========================================");
        System.out.println("  Cross-Language Code Mapper Started");
        System.out.println("  Backend Service Running on Port 8080");
        System.out.println("========================================");
    }
}