package com.example.llmrecruitmentsolution.repository;

import com.example.llmrecruitmentsolution.model.VacancyProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VacancyProfileRepository extends JpaRepository<VacancyProfile, Long> {
}