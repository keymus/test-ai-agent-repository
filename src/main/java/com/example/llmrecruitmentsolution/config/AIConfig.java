package com.example.llmrecruitmentsolution.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AIConfig {

    private final OpenAiChatModel openAiChatModel;

    public AIConfig(OpenAiChatModel openAiChatModel) {
        this.openAiChatModel = openAiChatModel;
    }

    @Bean
    public ChatClient chatClient() {
        return ChatClient.builder(openAiChatModel).build();
    }
}