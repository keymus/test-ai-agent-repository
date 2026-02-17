package com.example.loadtestingassistant.service;

import com.example.loadtestingassistant.model.Template;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class LoadTestingAssistantService {

    private final ChatClient chatClient;

    public LoadTestingAssistantService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    /**
     * Step 1: Check if template was used in creating the issue
     * @param issueDescription Description of the JIRA issue
     * @param templates List of available templates
     * @return Template that was used or recommended
     */
    public Template checkTemplateUsage(String issueDescription, List<Template> templates) {
        // Check if the issue description contains references to any specific template
        for (Template template : templates) {
            // Check if template name appears in the issue description or if specific template fields are present
            if (containsTemplateSignature(issueDescription, template)) {
                return template;
            }
        }

        // If no template is found, recommend the best matching template
        return recommendTemplate(issueDescription, templates);
    }

    /**
     * Check if the issue contains signature elements of a specific template
     */
    private boolean containsTemplateSignature(String issueDescription, Template template) {
        String lowerIssue = issueDescription.toLowerCase();
        
        // Check if template name appears in the issue
        if (lowerIssue.contains(template.getName().toLowerCase())) {
            return true;
        }

        // Check if key fields from the template appear in the issue
        int matchingFieldsCount = 0;
        for (String field : template.getFields()) {
            if (lowerIssue.contains(field.toLowerCase().split(":")[0].trim())) { // Take only the field name part
                matchingFieldsCount++;
            }
        }

        // If more than half of the template fields are present, consider it as using this template
        return matchingFieldsCount >= template.getFields().size() / 2;
    }

    /**
     * Recommend the most suitable template based on issue description
     */
    private Template recommendTemplate(String issueDescription, List<Template> templates) {
        Template bestMatch = null;
        int maxMatches = 0;

        for (Template template : templates) {
            int matches = countFieldMatches(issueDescription, template);
            if (matches > maxMatches) {
                maxMatches = matches;
                bestMatch = template;
            }
        }

        return bestMatch;
    }

    /**
     * Count how many fields from the template match the issue description
     */
    private int countFieldMatches(String issueDescription, Template template) {
        int matches = 0;
        String lowerIssue = issueDescription.toLowerCase();

        for (String field : template.getFields()) {
            if (lowerIssue.contains(field.toLowerCase().split(":")[0].trim())) {
                matches++;
            }
        }

        return matches;
    }

    /**
     * Step 2: Check compliance of the created issue with the specified template
     */
    public Map<String, Object> checkCompliance(String issueDescription, Template template) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Analyze the following JIRA issue description against the template '").append(template.getName()).append("'.\n\n");
        prompt.append("Template fields:\n");
        for (int i = 0; i < template.getFields().size(); i++) {
            prompt.append((i + 1)).append(". ").append(template.getFields().get(i)).append("\n");
        }
        prompt.append("\nIssue description:\n").append(issueDescription);
        prompt.append("\n\nCheck if all required fields from the template are filled in the issue description. ");
        prompt.append("Return a JSON object with the following structure: ");
        prompt.append("{");
        prompt.append("\"missing_fields\": [\"list of missing field names\"], ");
        prompt.append("\"present_fields\": [\"list of present field names\"], ");
        prompt.append("\"compliance_percentage\": number, ");
        prompt.append("\"recommendations\": [\"list of recommendations\"]");
        prompt.append("}");

        String response = chatClient.generate(prompt.toString());
        
        // Here we would parse the JSON response from AI
        // For now, returning a placeholder
        return Map.of(
            "missing_fields", List.of(),
            "present_fields", List.of(),
            "compliance_percentage", 100,
            "recommendations", List.of()
        );
    }

    /**
     * Step 3: Semantic analysis of the issue for contradictions
     */
    public Map<String, Object> semanticAnalysis(String issueDescription, String relatedStory) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Perform semantic analysis on the following JIRA issue description to detect logical inconsistencies, contradictions, or illogical information.\n\n");
        prompt.append("Issue description:\n").append(issueDescription);
        if (relatedStory != null && !relatedStory.isEmpty()) {
            prompt.append("\n\nRelated Story:\n").append(relatedStory);
        }
        prompt.append("\n\nIdentify any logical issues, contradictions, or inconsistencies in the information provided. ");
        prompt.append("Return a JSON object with the following structure: ");
        prompt.append("{");
        prompt.append("\"issues_found\": [\"list of identified issues\"], ");
        prompt.append("\"severity\": \"high|medium|low\", ");
        prompt.append("\"suggestions\": [\"list of suggestions to fix issues\"]");
        prompt.append("}");

        String response = chatClient.generate(prompt.toString());
        
        // Here we would parse the JSON response from AI
        // For now, returning a placeholder
        return Map.of(
            "issues_found", List.of(),
            "severity", "low",
            "suggestions", List.of()
        );
    }
}