package com.example.nt.assistant.service;

import com.example.nt.assistant.dto.JiraIssueDto;
import com.example.nt.assistant.dto.JiraIssueHistoryDto;
import com.example.nt.assistant.dto.TemplateDto;
import com.example.nt.assistant.model.IssueAnalysis;
import com.example.nt.assistant.model.Requirement;
import com.example.nt.assistant.model.Template;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class JiraAnalysisService {

    private final JiraClientService jiraClient;
    private final LLMService llmService;
    private final TemplateService templateService;
    private final NotificationService notificationService;

    public String fullAnalysisCycle(String issueKey) {
        log.info("Starting full analysis cycle for issue: {}", issueKey);
        
        try {
            // 1. Get issue details
            JiraIssueDto issue = jiraClient.getIssue(issueKey);
            
            // 2. Find template in history or suggest one
            Optional<String> templateFromHistory = findTemplateInHistory(issueKey);
            String selectedTemplate;
            Template template;
            
            if (templateFromHistory.isPresent()) {
                selectedTemplate = templateFromHistory.get();
                log.info("Found template in history: {}", selectedTemplate);
                
                // Find the corresponding template object based on the matched pattern
                if (selectedTemplate.contains("(НЕ регресс)")) {
                    template = templateService.findByType("REGRESSION");
                } else {
                    template = templateService.findByType("NEW_SERVICE");
                }
            } else {
                log.info("No template found in history, suggesting template based on semantics");
                template = analyzeAndSuggestTemplate(issue);
                selectedTemplate = template.getName();
            }
            
            // 3. Match issue with template
            var analysisResult = matchIssueWithTemplate(issue, template);
            
            // 4. Check for contradictions
            String contradictions = checkForContradictions(issue, template);
            
            // 5. Generate report
            String report = generateReport(selectedTemplate, 
                                         analysisResult.get("fulfilled"), 
                                         analysisResult.get("missing"), 
                                         contradictions);
            
            // 6. Create issue analysis object
            IssueAnalysis analysis = IssueAnalysis.builder()
                    .issueKey(issueKey)
                    .selectedTemplate(selectedTemplate)
                    .fulfilledRequirements(analysisResult.get("fulfilled"))
                    .missingRequirements(analysisResult.get("missing"))
                    .contradictions(contradictions)
                    .report(report)
                    .analyzedAt(LocalDateTime.now())
                    .build();
            
            // 7. Send report
            notificationService.sendReport(issueKey, report, issue.getAssigneeEmail());
            
            log.info("Analysis completed for issue: {}", issueKey);
            return report;
        } catch (Exception e) {
            log.error("Error during analysis of issue: " + issueKey, e);
            return "Error during analysis: " + e.getMessage();
        }
    }

    public Optional<String> findTemplateInHistory(String issueKey) {
        List<JiraIssueHistoryDto> history = jiraClient.getIssueHistory(issueKey);
        
        // Patterns for matching templates in history
        String[] templatePatterns = {
            "НТ КПК: (НЕ регресс) Проведение нагрузочного тестирования",
            "НТ КПК: Первичное проведение нагрузочного тестирования"
        };
        
        for (JiraIssueHistoryDto historyItem : history) {
            for (String pattern : templatePatterns) {
                if (historyItem.getDescription() != null && historyItem.getDescription().contains(pattern)) {
                    return Optional.of(pattern);
                }
            }
        }
        return Optional.empty();
    }

    public Template analyzeAndSuggestTemplate(JiraIssueDto issue) {
        String prompt = buildTemplateSelectionPrompt(issue);
        String llmResponse = llmService.getCompletion(prompt);
        
        // For now, we'll just pick a template based on keywords in the description
        // In a real implementation, we would parse the LLM response properly
        String description = issue.getDescription().toLowerCase();
        
        if (description.contains("новый сервис") || description.contains("первичное")) {
            return templateService.findByType("NEW_SERVICE");
        } else {
            return templateService.findByType("REGRESSION");
        }
    }

    private String buildTemplateSelectionPrompt(JiraIssueDto issue) {
        return """
            Анализируй задачу на нагрузочное тестирование и определи, какой шаблон используется:
            
            Задача: %s
            
            Доступные шаблоны:
            
            ШАБЛОН 1 (для существующих сервисов):
            - Ключевые признаки: "уже в ПРОМе", "изменение", "оптимизация"
            - Обязательные разделы: изменения в запросах, данных, внешних системах
            
            ШАБЛОН 2 (для новых сервисов):
            - Ключевые признаки: "первичное", "новый сервис", "новая функция"
            - Обязательные разделы: параметры нагрузки, SLA, первичные данные
            
            Проанализируй семантику и структуру задачи. Ответь в формате JSON:
            {
                "selectedTemplate": 1 или 2,
                "confidence": "высокая/средняя/низкая",
                "reasoning": "обоснование выбора"
            }
            """.formatted(issue.getDescription());
    }

    public java.util.Map<String, List<String>> matchIssueWithTemplate(JiraIssueDto issue, Template template) {
        List<String> missingRequirements = new ArrayList<>();
        List<String> fulfilledRequirements = new ArrayList<>();
        
        // For each requirement in the template, check if it's present in the issue
        for (Requirement requirement : template.getRequirements()) {
            String requirementCheckPrompt = buildRequirementCheckPrompt(
                issue.getDescription(),
                requirement
            );
            
            String checkResult = llmService.getCompletion(requirementCheckPrompt);
            
            if (checkResult.toLowerCase().contains("не_выполнено") || 
                checkResult.toLowerCase().contains("missing") ||
                checkResult.toLowerCase().contains("not found")) {
                missingRequirements.add(requirement.getName());
            } else {
                fulfilledRequirements.add(requirement.getName());
            }
        }
        
        java.util.HashMap<String, List<String>> result = new java.util.HashMap<>();
        result.put("fulfilled", fulfilledRequirements);
        result.put("missing", missingRequirements);
        return result;
    }

    private String buildRequirementCheckPrompt(String issueDescription, Requirement requirement) {
        return """
            Проверь, выполнено ли требование "%s" в описании задачи.
            
            Требование: %s
            
            Описание задачи: %s
            
            Ответь одним словом: ВЫПОЛНЕНО или НЕ_ВЫПОЛНЕНО
            Краткое обоснование: [1-2 предложения]
            """.formatted(
                requirement.getName(),
                requirement.getDescription(),
                issueDescription
            );
    }

    public String checkForContradictions(JiraIssueDto issue, Template template) {
        String prompt = """
            Проведи семантический анализ задачи на противоречия:
            
            Задача: %s
            
            Шаблон: %s
            
            Проверь следующие аспекты:
            1. Противоречия внутри описания (например, указано "новый сервис" но есть раздел "изменения")
            2. Несоответствие выбранному шаблону
            3. Пропущенные обязательные зависимости
            4. Логические несоответствия в требованиях
            
            Ответь в формате:
            - Найденные противоречия: [список]
            - Рекомендации: [список]
            """.formatted(issue.getDescription(), template.getName());
        
        return llmService.getCompletion(prompt);
    }

    public String generateReport(String templateSuggestion,
                                List<String> fulfilledRequirements,
                                List<String> missingRequirements,
                                String contradictions) {
        
        return """
            ## Отчет анализа задачи НТ
            
            ### 1. Определение шаблона
            %s
            
            ### 2. Сопоставление с шаблоном
            ✅ Выполненные требования:
            %s
            
            ❌ Отсутствующие требования:
            %s
            
            ### 3. Семантический анализ
            %s
            
            ### 4. Рекомендации
            1. Заполнить недостающие разделы
            2. Устранить выявленные противоречия
            3. Проверить корректность связей с Story
            
            Сгенерировано: %s
            """.formatted(
                templateSuggestion,
                String.join("\n", fulfilledRequirements),
                String.join("\n", missingRequirements),
                contradictions,
                LocalDateTime.now()
            );
    }

    public List<Template> getAllTemplates() {
        return templateService.getAllTemplates();
    }
}