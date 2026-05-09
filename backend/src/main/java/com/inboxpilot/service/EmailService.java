package com.inboxpilot.service;

import com.inboxpilot.dto.response.EmailResponse;
import com.inboxpilot.entity.Email;
import com.inboxpilot.entity.User;
import com.inboxpilot.exception.ResourceNotFoundException;
import com.inboxpilot.repository.EmailRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final EmailRepository emailRepository;

    public Page<EmailResponse> getEmails(User user, int page, int size, String search, String priority) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Email> emails;

        if (search != null && !search.isBlank()) {
            emails = emailRepository.searchEmails(user, search, pageable);
        } else if (priority != null && !priority.isBlank() && !priority.equalsIgnoreCase("ALL")) {
            try {
                Email.Priority p = Email.Priority.valueOf(priority.toUpperCase());
                emails = emailRepository.findByUserAndPriority(user, p, pageable);
            } catch (IllegalArgumentException e) {
                emails = emailRepository.findByUserOrderByTimestampDesc(user, pageable);
            }
        } else {
            emails = emailRepository.findByUserOrderByTimestampDesc(user, pageable);
        }

        return emails.map(this::toResponse);
    }

    public EmailResponse getEmailById(User user, Long id) {
        Email email = emailRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Email not found with id: " + id));

        if (!email.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Email not found");
        }

        // Mark as read
        if (!email.isRead()) {
            email.setRead(true);
            emailRepository.save(email);
        }

        return toResponse(email);
    }

    public EmailResponse markAsRead(User user, Long id) {
        Email email = emailRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Email not found"));
        email.setRead(true);
        return toResponse(emailRepository.save(email));
    }

    public void deleteEmail(User user, Long id) {
        Email email = emailRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Email not found"));
        if (!email.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Email not found");
        }
        emailRepository.delete(email);
    }

    public Email getEmailEntity(Long id) {
        return emailRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Email not found with id: " + id));
    }

    public EmailResponse toResponse(Email email) {
        return EmailResponse.builder()
                .id(email.getId())
                .sender(email.getSender())
                .senderEmail(email.getSenderEmail())
                .subject(email.getSubject())
                .body(email.getBody())
                .timestamp(email.getTimestamp())
                .priority(email.getPriority().name())
                .category(email.getCategory())
                .isRead(email.isRead())
                .hasReply(email.isHasReply())
                .hasSummary(email.getEmailSummary() != null)
                .hasAIReply(email.getAiReply() != null)
                .build();
    }
}
