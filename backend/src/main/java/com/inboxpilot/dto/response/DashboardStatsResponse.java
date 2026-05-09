package com.inboxpilot.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DashboardStatsResponse {
    private long totalEmails;
    private long urgentEmails;
    private long pendingReplies;
    private long aiDrafts;
    private long unreadEmails;
    private long importantEmails;
}
