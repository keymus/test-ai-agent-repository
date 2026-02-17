package com.example.loadtestingassistant.model;

import java.util.List;

public class Template {
    private int id;
    private String name;
    private List<String> fields;

    public Template() {}

    public Template(int id, String name, List<String> fields) {
        this.id = id;
        this.name = name;
        this.fields = fields;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<String> getFields() {
        return fields;
    }

    public void setFields(List<String> fields) {
        this.fields = fields;
    }
}