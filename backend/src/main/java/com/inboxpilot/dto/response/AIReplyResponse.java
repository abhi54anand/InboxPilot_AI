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
public class AIReplyResponse {
    private Long id;
    private Long emailId;
    private String professionalReply;
    private String conciseReply;
    private String friendlyReply;
    private LocalDateTime createdAt;
    private boolean cached;
}
