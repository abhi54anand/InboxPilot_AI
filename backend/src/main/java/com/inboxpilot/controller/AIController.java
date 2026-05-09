package com.inboxpilot.controller;

import com.inboxpilot.dto.response.AIReplyResponse;
import com.inboxpilot.dto.response.EmailSummaryResponse;
import com.inboxpilot.dto.response.PriorityClassifyResponse;
import com.inboxpilot.entity.Email;
import com.inboxpilot.service.AIService;
import com.inboxpilot.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AIController {

    private final AIService aiService;
    private final EmailService emailService;

    @PostMapping("/replies/{emailId}")
    public ResponseEntity<AIReplyResponse> generateReplies(@PathVariable Long emailId) {
        Email email = emailService.getEmailEntity(emailId);
        return ResponseEntity.ok(aiService.generateReplies(email));
    }

    @PostMapping("/summarize/{emailId}")
    public ResponseEntity<EmailSummaryResponse> summarizeEmail(@PathVariable Long emailId) {
        Email email = emailService.getEmailEntity(emailId);
        return ResponseEntity.ok(aiService.summarizeEmail(email));
    }

    @PostMapping("/classify/{emailId}")
    public ResponseEntity<PriorityClassifyResponse> classifyPriority(@PathVariable Long emailId) {
        Email email = emailService.getEmailEntity(emailId);
        return ResponseEntity.ok(aiService.classifyPriority(email));
    }
}
