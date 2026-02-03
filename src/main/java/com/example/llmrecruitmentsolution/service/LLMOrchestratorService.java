package com.example.llmrecruitmentsolution.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class LLMOrchestratorService {

    @Autowired
    private ChatClient chatClient;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Creates a structured vacancy profile and interview plan from a job description
     */
    public String generateVacancyProfile(String jobDescription) {
        String prompt = """
            Ты — опытный HR-специалист и технический рекрутер.
            Проанализируй описание вакансии ниже и строго верни ответ в формате JSON.

            ОПИСАНИЕ ВАКАНСИИ:
            {jobDescription}

            Структура JSON:
            {
              "candidate_profile": {
                "job_title": "строка",
                "experience_level": "строка (Junior/Mid/Senior)",
                "hard_skills": ["список", "ключевых", "технических", "навыков"],
                "soft_skills": ["список", "желаемых", "гибких", "навыков"],
                "key_responsibilities": ["список", "основных", "задач"],
                "bonus_skills": ["список", "необязательных", "но желательных", "навыков"]
              },
              "interview_plan": {
                "overview": "краткая цель собеседования",
                "stages": [
                  {
                    "stage_name": "название этапа",
                    "duration_minutes": число,
                    "topics": ["список", "тем"],
                    "sample_questions": ["список", "примерных", "вопросов"],
                    "evaluation_criteria": ["список", "критериев", "оценки"]
                  }
                  // ... другие этапы
                ]
              }
            }
            """;

        Map<String, Object> response = chatClient.prompt()
                .user(prompt.replace("{jobDescription}", jobDescription))
                .call()
                .entity(Map.class);

        try {
            return objectMapper.writeValueAsString(response);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error processing LLM response", e);
        }
    }

    /**
     * Analyzes a resume against a vacancy profile
     */
    public String analyzeResume(String vacancyProfileJson, String resumeText) {
        String prompt = """
            Ты — ассистент рекрутера. Сравни резюме кандидата с идеальным профилем вакансии.
            Дай краткий, полезный анализ для принятия решения о допуске к собеседованию.

            ПРОФИЛЬ ВАКАНСИИ (JSON):
            {vacancyProfileJson}

            РЕЗЮМЕ КАНДИДАТА:
            {resumeText}

            Проанализируй и строго верни ответ в JSON:
            {
              "verdict": "Рассматривать" | "Рассматривать с оговорками" | "Не рассматривать",
              "match_score_percent": число от 0 до 100,
              "hard_skills_match": {
                "matched": ["совпадающие", "навыки"],
                "missing": ["отсутствующие", "ключевые", "навыки"],
                "bonus": ["навыки", "из", "бонусного", "списка"]
              },
              "experience_analysis": "текстовый анализ соответствия уровня опыта",
              "strengths": ["список", "сильных", "сторон"],
              "risks": ["список", "рисков", "и", "несоответствий"],
              "suggested_interview_focus": ["список", "тем", "для", "проверки", "на", "собеседовании"]
            }
            """;

        Map<String, Object> response = chatClient.prompt()
                .user(prompt.replace("{vacancyProfileJson}", vacancyProfileJson)
                        .replace("{resumeText}", resumeText))
                .call()
                .entity(Map.class);

        try {
            return objectMapper.writeValueAsString(response);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error processing LLM response", e);
        }
    }
}