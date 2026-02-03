package com.example.llmrecruitmentsolution.service;

import com.example.llmrecruitmentsolution.model.ResumeAnalysis;
import com.example.llmrecruitmentsolution.repository.ResumeAnalysisRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ResumeAnalysisService {

    @Autowired
    private ResumeAnalysisRepository resumeAnalysisRepository;

    public ResumeAnalysis saveResumeAnalysis(ResumeAnalysis analysis) {
        return resumeAnalysisRepository.save(analysis);
    }

    public ResumeAnalysis findById(Long id) {
        return resumeAnalysisRepository.findById(id).orElse(null);
    }
}