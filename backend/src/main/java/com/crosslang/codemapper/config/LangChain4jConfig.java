package com.crosslang.codemapper.config;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.qdrant.QdrantEmbeddingStore;
import io.qdrant.client.QdrantClient;
import io.qdrant.client.QdrantGrpcClient;

@Configuration
public class LangChain4jConfig {
    
    @Autowired
    private ConfigServiceClient configServiceClient;
    
    @Value("${openai.api.key:}")
    private String openAiApiKey;
    
    @Value("${qdrant.host:localhost}")
    private String qdrantHost;
    
    @Value("${qdrant.port:6334}")
    private int qdrantPort;
    
    
    @Value("${qdrant.use-tls:false}")
    private boolean qdrantUseTls;
    
    @Bean
    public ChatLanguageModel openAiChatModel() {
        if (openAiApiKey == null || openAiApiKey.isEmpty()) {
            throw new IllegalStateException(
                "OpenAI API key is not configured. Please set OPENAI_API_KEY environment variable or openai.api.key property."
            );
        }
        return OpenAiChatModel.builder()
                .apiKey(openAiApiKey)
                .modelName(configServiceClient.getOpenAiModel())
                .temperature(0.3)
                .maxTokens(1000)
                .timeout(Duration.ofSeconds(60))
                .logRequests(true)
                .logResponses(false)
                .build();
    }
    
    @Bean
    public EmbeddingModel openAiEmbeddingModel() {
        if (openAiApiKey == null || openAiApiKey.isEmpty()) {
            throw new IllegalStateException(
                "OpenAI API key is not configured. Please set OPENAI_API_KEY environment variable or openai.api.key property."
            );
        }
        return OpenAiEmbeddingModel.builder()
                .apiKey(openAiApiKey)
                .modelName(configServiceClient.getOpenAiEmbeddingModel())
                .timeout(Duration.ofSeconds(30))
                .logRequests(false)
                .logResponses(false)
                .build();
    }
    
    @Bean
    public QdrantClient qdrantClient() {
        return new QdrantClient(
            QdrantGrpcClient.newBuilder(qdrantHost, qdrantPort, qdrantUseTls).build()
        );
    }
    
    @Bean
    public EmbeddingStore<TextSegment> embeddingStore(QdrantClient qdrantClient) {
        try {
            return QdrantEmbeddingStore.builder()
                    .client(qdrantClient)
                    .collectionName(configServiceClient.getQdrantCollectionName())
                    .build();
        } catch (Exception e) {
            return new ClearableInMemoryEmbeddingStore();
        }
    }
}