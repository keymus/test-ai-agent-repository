package com.example.nt.assistant.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JiraIssueDto {

    private String key;
    private String summary;
    private String description;
    private String issueType;
    private String status;
    private String priority;
    private String assigneeEmail;
    private Map<String, Object> fields;
    private List<JiraIssueHistoryDto> history;
}