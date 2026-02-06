package com.example.nt.assistant.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final JavaMailSender mailSender;
    private final JiraClientService jiraClient;

    public void sendReport(String issueKey, String report, String assigneeEmail) {
        log.info("Sending report for issue: {}, assignee: {}", issueKey, assigneeEmail);
        
        try {
            // 1. Add comment to Jira
            jiraClient.addComment(issueKey, report);
            
            // 2. Send email
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            
            helper.setTo(assigneeEmail);
            helper.setSubject("Анализ задачи НТ: " + issueKey);
            helper.setText(report, true);
            
            mailSender.send(message);
            
            log.info("Report sent successfully for issue: {}", issueKey);
        } catch (MessagingException e) {
            log.error("Error sending email notification", e);
            throw new RuntimeException("Failed to send email notification", e);
        }
    }
}