package com.mercan.document_analyzer.common.config;

import com.google.cloud.vertexai.VertexAI;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.vertexai.gemini.VertexAiGeminiChatModel;
import org.springframework.ai.vertexai.gemini.VertexAiGeminiChatOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SpringAiConfig {

    @Value("${spring.ai.vertex.ai.gemini.api-key}")
    private String apiKey;

    @Value("${spring.ai.vertex.ai.gemini.project-id}")
    private String projectId;

    @Value("${spring.ai.vertex.ai.gemini.location:us-central1}")
    private String location;

    @Value("${spring.ai.vertex.ai.gemini.model:gemini-pro}")
    private String model;

    @Value("${spring.ai.temperature}")
    private Double temperature;

    @Bean
    public ChatModel chatModel() {
        var options = VertexAiGeminiChatOptions.builder()
                .model(model)
                .temperature(temperature)
                .build();

       return VertexAiGeminiChatModel.builder()
                .defaultOptions(options)
                .vertexAI(new VertexAI(projectId , location)).build();


    }
}