package com.inboxpilot.service;

import com.inboxpilot.dto.response.DashboardStatsResponse;
import com.inboxpilot.entity.Email;
import com.inboxpilot.entity.User;
import com.inboxpilot.repository.AIReplyRepository;
import com.inboxpilot.repository.EmailRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final EmailRepository emailRepository;
    private final AIReplyRepository aiReplyRepository;

    public DashboardStatsResponse getStats(User user) {
        long total = emailRepository.countByUser(user);
        long urgent = emailRepository.countByUserAndPriority(user, Email.Priority.URGENT);
        long important = emailRepository.countByUserAndPriority(user, Email.Priority.IMPORTANT);
        long unread = emailRepository.countByUserAndIsRead(user, false);
        long withReply = emailRepository.countByUserAndHasReply(user, true);
        long aiDrafts = aiReplyRepository.count();

        return DashboardStatsResponse.builder()
                .totalEmails(total)
                .urgentEmails(urgent)
                .importantEmails(important)
                .unreadEmails(unread)
                .pendingReplies(total - withReply)
                .aiDrafts(aiDrafts)
                .build();
    }
}
