package com.example.nt.assistant.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Template {

    private String id;
    private String name;
    private String description;
    private List<Requirement> requirements;
    private String type; // REGRESSION or NEW_SERVICE
}