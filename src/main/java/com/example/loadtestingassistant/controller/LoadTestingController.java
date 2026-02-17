package com.example.loadtestingassistant.controller;

import com.example.loadtestingassistant.model.Template;
import com.example.loadtestingassistant.service.LoadTestingAssistantService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/nt-assistant")
public class LoadTestingController {

    private final LoadTestingAssistantService assistantService;

    public LoadTestingController(LoadTestingAssistantService assistantService) {
        this.assistantService = assistantService;
    }

    @PostMapping("/analyze-issue")
    public ResponseEntity<Map<String, Object>> analyzeIssue(
            @RequestBody IssueAnalysisRequest request) {
        
        // Step 1: Check template usage
        Template selectedTemplate = assistantService.checkTemplateUsage(request.getIssueDescription(), request.getTemplates());
        
        // Step 2: Check compliance with the template
        Map<String, Object> complianceResult = assistantService.checkCompliance(request.getIssueDescription(), selectedTemplate);
        
        // Step 3: Semantic analysis
        Map<String, Object> semanticResult = assistantService.semanticAnalysis(
            request.getIssueDescription(), 
            request.getRelatedStory()
        );
        
        // Combine results
        Map<String, Object> result = Map.of(
            "selected_template", selectedTemplate,
            "compliance_result", complianceResult,
            "semantic_analysis_result", semanticResult,
            "template_recommendation", selectedTemplate.getId() == 0 ? "No matching template found" : "Template matched"
        );
        
        return ResponseEntity.ok(result);
    }

    // Inner class to represent the request
    public static class IssueAnalysisRequest {
        private String issueDescription;
        private String relatedStory;
        private List<Template> templates;

        // Getters and setters
        public String getIssueDescription() {
            return issueDescription;
        }

        public void setIssueDescription(String issueDescription) {
            this.issueDescription = issueDescription;
        }

        public String getRelatedStory() {
            return relatedStory;
        }

        public void setRelatedStory(String relatedStory) {
            this.relatedStory = relatedStory;
        }

        public List<Template> getTemplates() {
            return templates;
        }

        public void setTemplates(List<Template> templates) {
            this.templates = templates;
        }
    }
}