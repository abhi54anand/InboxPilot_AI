package com.inboxpilot.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EmailSummaryResponse {
    private Long id;
    private Long emailId;
    private List<String> summaryPoints;
    private List<String> actionItems;
    private List<String> deadlines;
    private boolean cached;
}
