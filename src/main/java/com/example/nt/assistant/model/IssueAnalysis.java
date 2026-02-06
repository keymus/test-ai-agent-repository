package com.example.nt.assistant.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IssueAnalysis {

    private String issueKey;
    private String selectedTemplate;
    private List<String> fulfilledRequirements;
    private List<String> missingRequirements;
    private String contradictions;
    private String report;
    private LocalDateTime analyzedAt;
}