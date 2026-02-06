package com.example.nt.assistant.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JiraIssueHistoryDto {

    private String id;
    private String field;
    private String from;
    private String to;
    private String description;
    private LocalDateTime created;
    private String author;
}