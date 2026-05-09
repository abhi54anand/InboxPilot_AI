package com.inboxpilot.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PriorityClassifyResponse {
    private Long emailId;
    private String priority;
    private String reasoning;
}
