package com.crosslang.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

/**
 * AWS-Integrated Configuration Service
 * 
 * This microservice provides centralized configuration management using:
 * - AWS Systems Manager Parameter Store (Free Tier)
 * - Spring Cloud Config Server
 * - RESTful configuration APIs
 * - Real-time configuration updates
 * 
 * Features:
 * ✅ AWS Systems Manager Parameter Store integration
 * ✅ Centralized configuration management
 * ✅ Environment-specific configurations
 * ✅ Secure secrets management
 * ✅ Configuration versioning
 * ✅ Real-time configuration refresh
 * ✅ RESTful configuration APIs
 * ✅ Health monitoring and metrics
 */
@SpringBootApplication
@EnableConfigServer
public class ConfigServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ConfigServiceApplication.class, args);
        System.out.println("========================================");
        System.out.println("  🔧 AWS Configuration Service Started");
        System.out.println("  🌐 Config API: http://localhost:8083");
        System.out.println("  ☁️  AWS Parameter Store Integration");
        System.out.println("  🔄 Real-time Configuration Management");
        System.out.println("========================================");
    }
}
