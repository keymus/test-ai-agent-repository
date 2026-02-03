package com.example.llmrecruitmentsolution.model;

import jakarta.persistence.*;

@Entity
@Table(name = "resume_analyses")
public class ResumeAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "candidate_name")
    private String candidateName;

    @Column(name = "verdict")
    private String verdict;

    @Column(name = "match_score")
    private Integer matchScorePercent;

    @Lob
    @Column(name = "analysis_result_json")
    private String analysisResultJson; // Store the entire analysis as JSON string

    @ManyToOne
    @JoinColumn(name = "vacancy_profile_id")
    private VacancyProfile vacancyProfile;

    // Constructors
    public ResumeAnalysis() {}

    public ResumeAnalysis(String candidateName, String verdict, Integer matchScorePercent, 
                         String analysisResultJson, VacancyProfile vacancyProfile) {
        this.candidateName = candidateName;
        this.verdict = verdict;
        this.matchScorePercent = matchScorePercent;
        this.analysisResultJson = analysisResultJson;
        this.vacancyProfile = vacancyProfile;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCandidateName() {
        return candidateName;
    }

    public void setCandidateName(String candidateName) {
        this.candidateName = candidateName;
    }

    public String getVerdict() {
        return verdict;
    }

    public void setVerdict(String verdict) {
        this.verdict = verdict;
    }

    public Integer getMatchScorePercent() {
        return matchScorePercent;
    }

    public void setMatchScorePercent(Integer matchScorePercent) {
        this.matchScorePercent = matchScorePercent;
    }

    public String getAnalysisResultJson() {
        return analysisResultJson;
    }

    public void setAnalysisResultJson(String analysisResultJson) {
        this.analysisResultJson = analysisResultJson;
    }

    public VacancyProfile getVacancyProfile() {
        return vacancyProfile;
    }

    public void setVacancyProfile(VacancyProfile vacancyProfile) {
        this.vacancyProfile = vacancyProfile;
    }
}