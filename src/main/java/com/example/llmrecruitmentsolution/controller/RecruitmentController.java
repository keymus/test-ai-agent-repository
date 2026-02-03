package com.example.llmrecruitmentsolution.controller;

import com.example.llmrecruitmentsolution.model.ResumeAnalysis;
import com.example.llmrecruitmentsolution.model.VacancyProfile;
import com.example.llmrecruitmentsolution.service.LLMOrchestratorService;
import com.example.llmrecruitmentsolution.service.ResumeAnalysisService;
import com.example.llmrecruitmentsolution.service.VacancyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/recruitment")
@CrossOrigin(origins = "*") // Allow all origins for development
public class RecruitmentController {

    @Autowired
    private LLMOrchestratorService llmOrchestratorService;

    @Autowired
    private VacancyService vacancyService;

    @Autowired
    private ResumeAnalysisService resumeAnalysisService;

    /**
     * Task 1: Create vacancy profile and interview plan from job description
     */
    @PostMapping("/vacancy-profile")
    public ResponseEntity<Map<String, Object>> createVacancyProfile(@RequestBody Map<String, String> requestBody) {
        String jobDescription = requestBody.get("jobDescription");
        
        if (jobDescription == null || jobDescription.trim().isEmpty()) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Job description is required");
            return ResponseEntity.badRequest().body(errorResponse);
        }

        try {
            String profileJson = llmOrchestratorService.generateVacancyProfile(jobDescription);
            
            // Parse the JSON to extract candidate profile and interview plan
            // For now we'll just store the whole JSON string
            VacancyProfile profile = new VacancyProfile();
            profile.setInterviewPlanJson(profileJson);
            
            // We would normally parse the JSON here to populate individual fields
            // For this prototype, we're storing the full JSON response
            VacancyProfile savedProfile = vacancyService.saveVacancyProfile(profile);
            
            Map<String, Object> response = new HashMap<>();
            response.put("id", savedProfile.getId());
            response.put("profile", profileJson);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to generate vacancy profile: " + e.getMessage());
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }

    /**
     * Task 2: Analyze resume against a vacancy profile
     */
    @PostMapping("/analyze-resume")
    public ResponseEntity<Map<String, Object>> analyzeResume(
            @RequestParam("vacancyId") Long vacancyId,
            @RequestParam("resume") MultipartFile resumeFile,
            @RequestParam(value = "resumeText", required = false) String resumeText) {
        
        // Get the vacancy profile
        VacancyProfile vacancyProfile = vacancyService.findById(vacancyId);
        if (vacancyProfile == null) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Vacancy profile not found");
            return ResponseEntity.badRequest().body(errorResponse);
        }

        // Extract text from the resume file or use provided text
        String extractedResumeText;
        if (!resumeFile.isEmpty()) {
            try {
                extractedResumeText = extractTextFromResume(resumeFile);
            } catch (IOException e) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "Failed to extract text from resume file: " + e.getMessage());
                return ResponseEntity.internalServerError().body(errorResponse);
            }
        } else if (resumeText != null && !resumeText.trim().isEmpty()) {
            extractedResumeText = resumeText;
        } else {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Either resume file or resume text must be provided");
            return ResponseEntity.badRequest().body(errorResponse);
        }

        try {
            String analysisJson = llmOrchestratorService.analyzeResume(
                    vacancyProfile.getInterviewPlanJson(), extractedResumeText);
            
            // Create and save resume analysis
            ResumeAnalysis analysis = new ResumeAnalysis();
            analysis.setVacancyProfile(vacancyProfile);
            analysis.setAnalysisResultJson(analysisJson);
            
            // Extract candidate name from resume text (simple approach)
            String candidateName = extractCandidateName(extractedResumeText);
            analysis.setCandidateName(candidateName);
            
            ResumeAnalysis savedAnalysis = resumeAnalysisService.saveResumeAnalysis(analysis);
            
            Map<String, Object> response = new HashMap<>();
            response.put("id", savedAnalysis.getId());
            response.put("analysis", analysisJson);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to analyze resume: " + e.getMessage());
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }

    /**
     * Helper method to extract text from resume file (PDF, DOCX, etc.)
     */
    private String extractTextFromResume(MultipartFile file) throws IOException {
        String fileName = file.getOriginalFilename();
        if (fileName != null) {
            if (fileName.toLowerCase().endsWith(".pdf")) {
                // Use PDFBox to extract text from PDF
                org.apache.pdfbox.pdmodel.PDDocument document = org.apache.pdfbox.pdmodel.PDDocument.load(file.getInputStream());
                String text = org.apache.pdfbox.text.PDFTextStripper.getTextStripper().getText(document);
                document.close();
                return text;
            } else if (fileName.toLowerCase().endsWith(".docx")) {
                // Use Apache POI to extract text from DOCX
                org.apache.poi.xwpf.usermodel.XWPFDocument document = new org.apache.poi.xwpf.usermodel.XWPFDocument(file.getInputStream());
                org.apache.poi.xwpf.usermodel.XWPFParagraph paragraph = document.getParagraphs().get(0); // Simple extraction
                StringBuilder text = new StringBuilder();
                for (org.apache.poi.xwpf.usermodel.XWPFParagraph p : document.getParagraphs()) {
                    text.append(p.getText()).append("\n");
                }
                document.close();
                return text.toString();
            } else if (fileName.toLowerCase().endsWith(".doc")) {
                // Use Apache POI to extract text from DOC
                org.apache.poi.hwpf.HWPFDocument document = new org.apache.poi.hwpf.HWPFDocument(file.getInputStream());
                String text = document.getText();
                document.close();
                return text;
            }
        }
        // If file type is not recognized, treat as plain text
        return new String(file.getBytes());
    }

    /**
     * Simple helper method to extract candidate name from resume text
     */
    private String extractCandidateName(String resumeText) {
        // This is a simple implementation - in a real application you'd want more sophisticated NLP
        String[] lines = resumeText.split("\\r?\\n");
        for (String line : lines) {
            line = line.trim();
            if (!line.isEmpty() && Character.isLetter(line.charAt(0))) {
                // Return the first line that looks like a name (starts with letter and has reasonable length)
                if (line.length() < 100) {
                    return line;
                }
            }
        }
        return "Unknown Candidate";
    }

    /**
     * Endpoint to get a specific vacancy profile by ID
     */
    @GetMapping("/vacancy-profile/{id}")
    public ResponseEntity<VacancyProfile> getVacancyProfile(@PathVariable Long id) {
        VacancyProfile profile = vacancyService.findById(id);
        if (profile != null) {
            return ResponseEntity.ok(profile);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Endpoint to get a specific resume analysis by ID
     */
    @GetMapping("/resume-analysis/{id}")
    public ResponseEntity<ResumeAnalysis> getResumeAnalysis(@PathVariable Long id) {
        ResumeAnalysis analysis = resumeAnalysisService.findById(id);
        if (analysis != null) {
            return ResponseEntity.ok(analysis);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}