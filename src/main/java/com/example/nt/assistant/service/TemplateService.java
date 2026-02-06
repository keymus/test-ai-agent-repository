package com.example.nt.assistant.service;

import com.example.nt.assistant.dto.TemplateDto;
import com.example.nt.assistant.model.Requirement;
import com.example.nt.assistant.model.Template;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TemplateService {

    private List<Template> templates;

    @PostConstruct
    public void initializeTemplates() {
        log.info("Initializing templates...");
        
        // Template 1: For existing services (regression testing)
        List<Requirement> template1Requirements = Arrays.asList(
                Requirement.builder()
                        .id("req1")
                        .name("Ссылка на требования")
                        .description("Функциональные/нефункциональные требования")
                        .mandatory(true)
                        .build(),
                Requirement.builder()
                        .id("req2")
                        .name("Изменение профиля тестовых данных")
                        .description("Новый профиль по тестовым данным")
                        .mandatory(true)
                        .build(),
                Requirement.builder()
                        .id("req3")
                        .name("Изменение запроса/ответа сервиса")
                        .description("Новый пример запроса/ответа тестируемого сервиса + curl")
                        .mandatory(true)
                        .build(),
                Requirement.builder()
                        .id("req4")
                        .name("Изменение взаимодействия с внешними системами")
                        .description("Новые SLA по времени ответа для внешней системы")
                        .mandatory(true)
                        .build(),
                Requirement.builder()
                        .id("req5")
                        .name("Изменение взаимодействия с Kafka")
                        .description("Новые названия топиков")
                        .mandatory(false)
                        .build(),
                Requirement.builder()
                        .id("req6")
                        .name("Оптимизация производительности")
                        .description("Описание улучшений и ожидаемый эффект")
                        .mandatory(false)
                        .build()
        );

        Template template1 = Template.builder()
                .id("TEMPLATE_1")
                .name("НТ КПК: (НЕ регресс) Проведение нагрузочного тестирования сервисов, которые уже в ПРОМе")
                .description("Для сервисов, которые уже находятся в продакшене и претерпевают изменения")
                .requirements(template1Requirements)
                .type("REGRESSION")
                .build();

        // Template 2: For new services
        List<Requirement> template2Requirements = Arrays.asList(
                Requirement.builder()
                        .id("req1")
                        .name("Ссылка на требования")
                        .description("Функциональные/нефункциональные требования")
                        .mandatory(true)
                        .build(),
                Requirement.builder()
                        .id("req2")
                        .name("Параметры нагрузки и производительности")
                        .description("Нагрузка, с которой планируется работа с сервисом")
                        .mandatory(true)
                        .build(),
                Requirement.builder()
                        .id("req3")
                        .name("Тестовые данные")
                        .description("Профиль по тестовым данным")
                        .mandatory(true)
                        .build(),
                Requirement.builder()
                        .id("req4")
                        .name("Интерфейс тестируемого сервиса")
                        .description("Пример запроса/ответа тестируемого сервиса + curl")
                        .mandatory(true)
                        .build(),
                Requirement.builder()
                        .id("req5")
                        .name("Взаимодействие с внешними системами")
                        .description("SLA по времени ответа для внешней системы")
                        .mandatory(false)
                        .build(),
                Requirement.builder()
                        .id("req6")
                        .name("Взаимодействие с Kafka")
                        .description("Названия топиков для взаимодействия")
                        .mandatory(false)
                        .build()
        );

        Template template2 = Template.builder()
                .id("TEMPLATE_2")
                .name("НТ КПК: Первичное проведение нагрузочного тестирования (новый сервис)")
                .description("Для новых сервисов/функций, впервые проходящих нагрузочное тестирование")
                .requirements(template2Requirements)
                .type("NEW_SERVICE")
                .build();

        this.templates = Arrays.asList(template1, template2);
    }

    public List<Template> getAllTemplates() {
        return templates;
    }

    public Optional<Template> findById(String id) {
        return templates.stream()
                .filter(t -> t.getId().equals(id))
                .findFirst();
    }

    public Template findByType(String type) {
        return templates.stream()
                .filter(t -> t.getType().equalsIgnoreCase(type))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Template not found for type: " + type));
    }
}