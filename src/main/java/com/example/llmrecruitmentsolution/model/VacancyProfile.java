package com.example.llmrecruitmentsolution.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "vacancy_profiles")
public class VacancyProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "job_title")
    private String jobTitle;

    @Column(name = "experience_level")
    private String experienceLevel;

    @ElementCollection
    @CollectionTable(name = "vacancy_hard_skills", joinColumns = @JoinColumn(name = "profile_id"))
    @Column(name = "skill")
    private List<String> hardSkills;

    @ElementCollection
    @CollectionTable(name = "vacancy_soft_skills", joinColumns = @JoinColumn(name = "profile_id"))
    @Column(name = "skill")
    private List<String> softSkills;

    @ElementCollection
    @CollectionTable(name = "vacancy_responsibilities", joinColumns = @JoinColumn(name = "profile_id"))
    @Column(name = "responsibility")
    private List<String> keyResponsibilities;

    @ElementCollection
    @CollectionTable(name = "vacancy_bonus_skills", joinColumns = @JoinColumn(name = "profile_id"))
    @Column(name = "skill")
    private List<String> bonusSkills;

    @Lob
    @Column(name = "interview_plan_json")
    private String interviewPlanJson; // Store the entire plan as JSON string

    // Constructors
    public VacancyProfile() {}

    public VacancyProfile(String jobTitle, String experienceLevel, List<String> hardSkills, 
                         List<String> softSkills, List<String> keyResponsibilities, List<String> bonusSkills, 
                         String interviewPlanJson) {
        this.jobTitle = jobTitle;
        this.experienceLevel = experienceLevel;
        this.hardSkills = hardSkills;
        this.softSkills = softSkills;
        this.keyResponsibilities = keyResponsibilities;
        this.bonusSkills = bonusSkills;
        this.interviewPlanJson = interviewPlanJson;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getExperienceLevel() {
        return experienceLevel;
    }

    public void setExperienceLevel(String experienceLevel) {
        this.experienceLevel = experienceLevel;
    }

    public List<String> getHardSkills() {
        return hardSkills;
    }

    public void setHardSkills(List<String> hardSkills) {
        this.hardSkills = hardSkills;
    }

    public List<String> getSoftSkills() {
        return softSkills;
    }

    public void setSoftSkills(List<String> softSkills) {
        this.softSkills = softSkills;
    }

    public List<String> getKeyResponsibilities() {
        return keyResponsibilities;
    }

    public void setKeyResponsibilities(List<String> keyResponsibilities) {
        this.keyResponsibilities = keyResponsibilities;
    }

    public List<String> getBonusSkills() {
        return bonusSkills;
    }

    public void setBonusSkills(List<String> bonusSkills) {
        this.bonusSkills = bonusSkills;
    }

    public String getInterviewPlanJson() {
        return interviewPlanJson;
    }

    public void setInterviewPlanJson(String interviewPlanJson) {
        this.interviewPlanJson = interviewPlanJson;
    }
}