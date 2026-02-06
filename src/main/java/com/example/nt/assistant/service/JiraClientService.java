package com.example.nt.assistant.service;

import com.example.nt.assistant.dto.JiraIssueDto;
import com.example.nt.assistant.dto.JiraIssueHistoryDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class JiraClientService {

    private final RestClient jiraRestClient;

    public JiraIssueDto getIssue(String issueKey) {
        log.info("Fetching issue: {}", issueKey);
        
        // Here we would make the actual call to Jira API
        // For now, returning a mock object since we don't have real Jira connection
        return JiraIssueDto.builder()
                .key(issueKey)
                .summary("Load Testing Task")
                .description("Example load testing task description")
                .issueType("Task")
                .status("Open")
                .assigneeEmail("test@example.com")
                .build();
    }

    public List<JiraIssueHistoryDto> getIssueHistory(String issueKey) {
        log.info("Fetching history for issue: {}", issueKey);
        
        // Mock implementation - in real scenario, this would fetch actual history from Jira
        return List.of();
    }

    public void addComment(String issueKey, String comment) {
        log.info("Adding comment to issue: {}", issueKey);
        
        // Here we would make the actual call to add comment to Jira
        // Mock implementation for now
    }
}