package com.example.loadtestingassistant.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class AiConfig {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${openai.api.key}")
    private String openaiApiKey;

    @Bean
    public ChatClient chatClient() {
        return ChatClient.builder()
                .defaultHeader("Authorization", "Bearer " + openaiApiKey)
                .defaultModel("gpt-3.5-turbo")
                .build();
    }
}