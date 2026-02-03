package com.example.llmrecruitmentsolution.service;

import com.example.llmrecruitmentsolution.model.VacancyProfile;
import com.example.llmrecruitmentsolution.repository.VacancyProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class VacancyService {

    @Autowired
    private VacancyProfileRepository vacancyProfileRepository;

    public VacancyProfile saveVacancyProfile(VacancyProfile profile) {
        return vacancyProfileRepository.save(profile);
    }

    public VacancyProfile findById(Long id) {
        return vacancyProfileRepository.findById(id).orElse(null);
    }
}