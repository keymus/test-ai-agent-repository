package com.example.nt.assistant.config;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@RequiredArgsConstructor
public class JiraConfig {

    @Value("${jira.url}")
    private String jiraUrl;

    @Value("${jira.username}")
    private String username;

    @Value("${jira.token}")
    private String token;

    @Value("${jira.api-path}")
    private String apiPath;

    @Bean
    public RestClient jiraRestClient(RestClient.Builder builder) {
        return builder
                .baseUrl(jiraUrl + apiPath)
                .defaultHeaders(headers -> {
                    headers.setBasicAuth(username, token);
                    headers.add("Accept", "application/json");
                    headers.add("Content-Type", "application/json");
                })
                .build();
    }
}