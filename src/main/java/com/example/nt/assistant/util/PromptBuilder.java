package com.example.nt.assistant.util;

import com.example.nt.assistant.dto.JiraIssueDto;
import com.example.nt.assistant.model.Requirement;
import com.example.nt.assistant.model.Template;
import org.springframework.stereotype.Component;

@Component
public class PromptBuilder {

    public String buildTemplateSelectionPrompt(JiraIssueDto issue) {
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

    public String buildRequirementCheckPrompt(String issueDescription, Requirement requirement) {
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

    public String buildContradictionCheckPrompt(JiraIssueDto issue, Template template) {
        return """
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
    }
}