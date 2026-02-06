package com.example.nt.assistant.controller;

import com.example.nt.assistant.dto.TemplateDto;
import com.example.nt.assistant.model.Template;
import com.example.nt.assistant.service.JiraAnalysisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/analysis")
@RequiredArgsConstructor
public class AnalysisController {

    private final JiraAnalysisService analysisService;

    @PostMapping("/analyze/{issueKey}")
    public ResponseEntity<String> analyzeIssue(@PathVariable String issueKey) {
        try {
            log.info("Received request to analyze issue: {}", issueKey);
            // Run full analysis cycle
            String result = analysisService.fullAnalysisCycle(issueKey);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error analyzing issue: " + issueKey, e);
            return ResponseEntity.status(500)
                    .body("Ошибка анализа: " + e.getMessage());
        }
    }

    @GetMapping("/templates")
    public ResponseEntity<List<Template>> getTemplates() {
        return ResponseEntity.ok(analysisService.getAllTemplates());
    }
}