package com.example.loadtestingassistant.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.atlassian.jira.rest.client.api.JiraRestClient;
import com.atlassian.jira.rest.client.api.JiraRestClientFactory;
import com.atlassian.jira.rest.client.internal.async.AsynchronousJiraRestClientFactory;
import java.net.URI;

@Configuration
public class JiraConfig {

    @Value("${jira.uri}")
    private String jiraUri;

    @Value("${jira.username}")
    private String username;

    @Value("${jira.token}")
    private String token;

    @Bean
    public JiraRestClient jiraRestClient() throws Exception {
        JiraRestClientFactory factory = new AsynchronousJiraRestClientFactory();
        return factory.createWithBasicHttpAuthentication(new URI(jiraUri), username, token);
    }
}