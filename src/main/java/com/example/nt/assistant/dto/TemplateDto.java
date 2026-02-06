package com.example.nt.assistant.dto;

import com.example.nt.assistant.model.Requirement;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TemplateDto {

    private String id;
    private String name;
    private String description;
    private List<Requirement> requirements;
    private String type; // REGRESSION or NEW_SERVICE
}