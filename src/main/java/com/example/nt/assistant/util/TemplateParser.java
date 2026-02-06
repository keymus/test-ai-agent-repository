package com.example.nt.assistant.util;

import com.example.nt.assistant.dto.TemplateDto;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class TemplateParser {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public TemplateDto parseTemplateFromLLMResponse(String llmResponse) {
        try {
            // Attempt to extract JSON from the LLM response
            int jsonStart = llmResponse.indexOf('{');
            int jsonEnd = llmResponse.lastIndexOf('}');
            
            if (jsonStart != -1 && jsonEnd != -1 && jsonEnd >= jsonStart) {
                String jsonString = llmResponse.substring(jsonStart, jsonEnd + 1);
                
                JsonNode jsonNode = objectMapper.readTree(jsonString);
                
                TemplateDto templateDto = new TemplateDto();
                templateDto.setId("TEMPLATE_" + jsonNode.get("selectedTemplate").asText());
                templateDto.setName("Template " + jsonNode.get("selectedTemplate").asText());
                
                return templateDto;
            } else {
                // If no valid JSON found, return a default template
                log.warn("Could not find valid JSON in LLM response: {}", llmResponse);
                TemplateDto templateDto = new TemplateDto();
                templateDto.setId("TEMPLATE_DEFAULT");
                templateDto.setName("Default Template");
                return templateDto;
            }
        } catch (Exception e) {
            log.error("Error parsing LLM response: ", e);
            TemplateDto templateDto = new TemplateDto();
            templateDto.setId("TEMPLATE_ERROR");
            templateDto.setName("Error Template");
            return templateDto;
        }
    }
}