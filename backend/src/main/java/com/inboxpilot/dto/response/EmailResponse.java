package com.inboxpilot.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EmailResponse {
    private Long id;
    private String sender;
    private String senderEmail;
    private String subject;
    private String body;
    private LocalDateTime timestamp;
    private String priority;
    private String category;
    private boolean isRead;
    private boolean hasReply;
    private boolean hasSummary;
    private boolean hasAIReply;
}
