package com.inboxpilot.controller;

import com.inboxpilot.dto.response.EmailResponse;
import com.inboxpilot.entity.User;
import com.inboxpilot.service.AuthService;
import com.inboxpilot.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/emails")
@RequiredArgsConstructor
public class EmailController {

    private final EmailService emailService;
    private final AuthService authService;

    @GetMapping
    public ResponseEntity<Page<EmailResponse>> getEmails(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String priority) {
        User user = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(emailService.getEmails(user, page, size, search, priority));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmailResponse> getEmail(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        User user = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(emailService.getEmailById(user, id));
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<EmailResponse> markAsRead(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        User user = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(emailService.markAsRead(user, id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmail(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        User user = authService.getCurrentUser(userDetails.getUsername());
        emailService.deleteEmail(user, id);
        return ResponseEntity.noContent().build();
    }
}
