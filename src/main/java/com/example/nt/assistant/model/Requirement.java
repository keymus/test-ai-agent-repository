package com.example.nt.assistant.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Requirement {

    private String id;
    private String name;
    private String description;
    private boolean mandatory;
}