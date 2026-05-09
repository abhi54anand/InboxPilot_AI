package com.inboxpilot.service;

import com.inboxpilot.entity.Email;
import com.inboxpilot.entity.User;
import com.inboxpilot.repository.EmailRepository;
import com.inboxpilot.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailSeedService implements ApplicationRunner {

    private final UserRepository userRepository;
    private final EmailRepository emailRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.existsByEmail("demo@inboxpilot.ai")) {
            log.info("Seed data already exists. Skipping.");
            return;
        }

        User user = userRepository.save(User.builder()
                .name("Alex Morgan")
                .email("demo@inboxpilot.ai")
                .password(passwordEncoder.encode("demo1234"))
                .role("USER")
                .build());

        emailRepository.saveAll(buildEmails(user));
        log.info("Seeded demo user and 30 emails successfully.");
    }

    private List<Email> buildEmails(User user) {
        LocalDateTime now = LocalDateTime.now();
        return List.of(
            email(user, "Sarah Chen", "sarah.chen@acmecorp.com", "URGENT: Production API Down - Customer Impact", "Hi Alex,\n\nWe're seeing critical failures in the production API gateway. Over 500 customers are affected and cannot access their dashboards. The error rate has spiked to 98% in the last 15 minutes.\n\nError logs show: ConnectionPoolTimeoutException at DatabaseConnectionPool.java:234\n\nThis is a P0 incident. We need immediate action. Please escalate to the on-call engineering team.\n\nBest,\nSarah\nCTO, Acme Corp", now.minusMinutes(10), Email.Priority.URGENT, "CLIENT"),
            email(user, "DevOps Team", "devops@internal.io", "ALERT: Memory Usage at 94% on prod-server-03", "Automated alert from monitoring system.\n\nServer: prod-server-03\nCurrent Memory: 94%\nThreshold: 85%\nTime: " + now.minusMinutes(25) + "\n\nImmediate action required. Please review running processes and consider scaling horizontally.", now.minusMinutes(25), Email.Priority.URGENT, "TECH"),
            email(user, "Michael Torres", "m.torres@client-x.com", "Re: Integration Deadline - We Cannot Wait Any Longer", "Alex,\n\nI've sent three follow-ups now with no response. Our board meeting is on Friday and we need the OAuth integration complete. If this isn't resolved by EOD tomorrow, we will be escalating to your VP.\n\nPlease respond ASAP.\n\nMichael Torres\nVP Engineering, ClientX", now.minusHours(1), Email.Priority.URGENT, "CLIENT"),
            email(user, "HR Department", "hr@company.com", "Action Required: Complete Compliance Training by Friday", "Dear Alex,\n\nThis is a reminder that all employees must complete mandatory compliance training by this Friday. Failure to complete will result in system access being temporarily suspended.\n\nClick here to access the portal: https://training.company.internal\n\nModules required:\n- Data Privacy (GDPR)\n- Information Security\n- Code of Conduct\n\nHR Team", now.minusHours(2), Email.Priority.URGENT, "HR"),
            email(user, "Jennifer Walsh", "j.walsh@enterprise.com", "Security Vulnerability Reported in Your SDK", "Hi,\n\nOur security team has identified a critical CVE in the SDK version 2.3.1 you shipped last month. It allows unauthenticated remote code execution via the deserialization endpoint.\n\nCVSS Score: 9.8 (Critical)\nAffected: All customers on SDK < 2.4.0\n\nWe need a patch within 24 hours.\n\nJennifer Walsh\nSecurity Lead", now.minusHours(3), Email.Priority.URGENT, "TECH"),
            email(user, "David Kim", "d.kim@company.com", "Q2 Sprint Planning - Input Needed by Today", "Hey Alex,\n\nWe're finalizing the Q2 roadmap and need your input on the AI features prioritization. Please fill out this doc before EOD so we can finalize sprint assignments.\n\nKey decisions needed:\n1. Should we prioritize email summarization or reply suggestions first?\n2. Do we allocate 2 weeks or 3 weeks for the AI integration sprint?\n\nThanks!\nDavid", now.minusHours(4), Email.Priority.IMPORTANT, "MEETING"),
            email(user, "AWS Billing", "billing@aws.amazon.com", "Your AWS Bill is 340% Higher Than Last Month", "Hello,\n\nYour AWS bill for April has been calculated at $12,847.32, which is 340% higher than March ($2,908.11).\n\nTop cost drivers:\n- EC2 (m5.4xlarge x12): $6,240.00\n- RDS Multi-AZ: $2,100.00\n- Data Transfer: $1,890.00\n\nPlease review your usage to avoid budget overrun.", now.minusHours(5), Email.Priority.IMPORTANT, "TECH"),
            email(user, "Rachel Green", "r.green@company.com", "Performance Review Schedule - Please Confirm Your Slot", "Hi Alex,\n\nPerformance reviews are scheduled for next week. Please confirm your preferred time slot:\n\nOption A: Monday 2:00 PM - 3:00 PM\nOption B: Tuesday 10:00 AM - 11:00 AM\nOption C: Wednesday 3:00 PM - 4:00 PM\n\nAlso, please complete your self-assessment form by Sunday.\n\nBest,\nRachel (HR)", now.minusHours(6), Email.Priority.IMPORTANT, "HR"),
            email(user, "Tom Bradley", "t.bradley@client-y.com", "Contract Renewal Discussion - Meeting Request", "Dear Alex,\n\nOur annual contract expires on June 30th. We'd like to schedule a call to discuss renewal terms and explore upgrading to the Enterprise plan.\n\nWe're interested in:\n- Dedicated support SLA\n- Custom AI model fine-tuning\n- SSO integration\n\nAre you available for a 30-minute call this week?\n\nBest,\nTom", now.minusHours(8), Email.Priority.IMPORTANT, "CLIENT"),
            email(user, "CI/CD Pipeline", "noreply@github.com", "Build Failed: main branch - Deploy blocked", "GitHub Actions Alert\n\nRepository: inboxpilot-backend\nBranch: main\nCommit: a3f9b12\nStatus: FAILED\n\nFailed step: Integration Tests\nError: 3 tests failed\n- AuthControllerTest.testLoginWithInvalidCredentials\n- EmailServiceTest.testPaginationBoundary\n- AIServiceTest.testGeminiAPITimeout\n\nAction required: Fix failing tests before deployment.", now.minusHours(9), Email.Priority.IMPORTANT, "TECH"),
            email(user, "Lisa Park", "l.park@company.com", "Team Lunch This Friday - Please RSVP", "Hi everyone,\n\nWe're organizing a team lunch this Friday at The Garden Restaurant (12:30 PM). Please RSVP by Wednesday so we can make the reservation.\n\nMenu options:\n- Vegetarian\n- Non-vegetarian\n- Vegan\n\nLooking forward to seeing everyone!\nLisa", now.minusHours(10), Email.Priority.INFORMATIONAL, "HR"),
            email(user, "Product Team", "product@company.com", "Feature Announcement: InboxPilot v2.0 Release Notes", "Hi team,\n\nWe're excited to share the release notes for InboxPilot v2.0 launching next Monday:\n\n✨ New Features:\n- AI-powered reply suggestions (3 tones)\n- Smart email summarization\n- Priority classification engine\n- Dark mode UI\n- Keyboard shortcuts\n\nPlease review and share feedback by Thursday.\n\nProduct Team", now.minusHours(11), Email.Priority.INFORMATIONAL, "TECH"),
            email(user, "Marcus Johnson", "m.johnson@partner.com", "Partnership Proposal: AI Email Integration", "Hi Alex,\n\nI came across InboxPilot and believe there's a strong synergy with our CRM platform. We serve 50,000 SMB customers who struggle with email management.\n\nI'd love to explore a technical partnership where InboxPilot AI powers email intelligence within our platform.\n\nWould you be open to a 20-minute exploratory call?\n\nBest,\nMarcus Johnson\nCBO, PartnerCo", now.minusHours(12), Email.Priority.IMPORTANT, "CLIENT"),
            email(user, "Finance Team", "finance@company.com", "Budget Approval Required: Q2 AI Infrastructure", "Hi Alex,\n\nThe Q2 AI infrastructure budget proposal requires your approval:\n\nItem breakdown:\n- GPU cluster (A100 x8): $24,000/month\n- Gemini API credits: $5,000/month\n- Monitoring tools: $800/month\n\nTotal: $29,800/month\n\nPlease approve or reject in the budget portal by April 30th.\n\nFinance Team", now.minusHours(13), Email.Priority.IMPORTANT, "HR"),
            email(user, "Priya Sharma", "p.sharma@company.com", "Code Review Request: AI Reply Generation Module", "Hey Alex,\n\nI've submitted a PR for the AI reply generation module. Would appreciate your review before we merge to main.\n\nChanges include:\n- Gemini API client with retry logic\n- Response parsing and JSON extraction\n- Fallback mechanism for API failures\n- Unit tests (92% coverage)\n\nPR link: github.com/company/inboxpilot/pull/47\n\nThanks!\nPriya", now.minusHours(14), Email.Priority.INFORMATIONAL, "TECH"),
            email(user, "Office Manager", "office@company.com", "Office Access Update: New Badge System Starting Monday", "Dear Team,\n\nStarting Monday, we're transitioning to the new RFID badge access system. Your old access cards will be deactivated.\n\nAction required:\n1. Collect your new badge from reception (9AM - 5PM this week)\n2. Register your badge at: access.company.internal\n3. Test access before Friday\n\nContact facilities@company.com for issues.\n\nOffice Management", now.minusHours(15), Email.Priority.INFORMATIONAL, "HR"),
            email(user, "Kevin O'Brien", "k.obrien@client-z.com", "Thank You - Excellent Support Experience", "Hi Alex,\n\nJust wanted to take a moment to say thank you for the exceptional support your team provided during our migration last week. The process was smooth and your engineer, Priya, went above and beyond.\n\nWe're very happy with InboxPilot and plan to expand our license to 200 seats.\n\nKeep up the great work!\n\nKevin O'Brien\nCOO, ClientZ", now.minusHours(16), Email.Priority.INFORMATIONAL, "CLIENT"),
            email(user, "Security Scanner", "security@company.com", "Weekly Security Scan Report - 2 Issues Found", "Weekly Security Report\nScan Date: " + now.minusDays(1) + "\n\nIssues Found: 2\n\n[MEDIUM] Outdated dependency: spring-boot 3.1.0 → upgrade to 3.2.5\n[LOW] HTTP headers missing: X-Content-Type-Options\n\nPassed: 47 checks\nFailed: 2 checks\n\nFull report: security.company.internal/reports/weekly-2024-04", now.minusHours(18), Email.Priority.IMPORTANT, "TECH"),
            email(user, "Amanda Foster", "a.foster@company.com", "New Employee Onboarding - Please Welcome James Liu", "Hi Alex,\n\nPlease join me in welcoming James Liu who is joining us as Senior Backend Engineer starting Monday!\n\nJames comes from Google with 6 years of experience in distributed systems. He'll be joining your team.\n\nAction items for you:\n- Set up his development environment\n- Schedule a 1:1 for Monday afternoon\n- Add him to relevant Slack channels\n\nExcited to have James on board!\nAmanda (HR)", now.minusHours(20), Email.Priority.INFORMATIONAL, "HR"),
            email(user, "Analytics Platform", "alerts@analytics.io", "Traffic Spike Detected: 5x Normal Load", "Automated Alert\n\nTime: " + now.minusHours(22) + "\nEvent: Unusual traffic spike detected\n\nMetrics:\n- Requests/sec: 4,230 (normal: 850)\n- P99 latency: 2,340ms (threshold: 500ms)\n- Error rate: 12% (threshold: 1%)\n- Active users: 8,450 (normal: 1,600)\n\nPossible causes: Marketing campaign, viral content, DDoS.\nPlease investigate immediately.", now.minusHours(22), Email.Priority.URGENT, "TECH"),
            email(user, "Zoom", "noreply@zoom.us", "Recording Available: Quarterly Board Meeting", "Your meeting recording is ready.\n\nMeeting: Q1 2024 Board Meeting\nDate: April 15, 2024\nDuration: 2h 34m\n\nAttendees: 12\nKey topics discussed:\n- Q1 revenue: $2.3M (↑ 34% YoY)\n- AI product roadmap\n- Series B fundraising timeline\n- Hiring plan: 25 engineers by Q3\n\nView recording: zoom.us/rec/abc123\nExpires in 30 days.", now.minusDays(1), Email.Priority.INFORMATIONAL, "MEETING"),
            email(user, "Emily Zhang", "e.zhang@company.com", "Design System Update: New Component Library v3", "Hi team,\n\nThe new design system v3 is ready for review. Key updates:\n\n🎨 New components:\n- AI suggestion cards\n- Priority badge variants\n- Loading skeleton animations\n- Toast notification system\n\n📐 Updated:\n- Color tokens for dark mode\n- Typography scale\n- Spacing system\n\nFigma link: figma.com/file/design-system-v3\nStorybook: storybook.company.internal\n\nEmily (Design)", now.minusDays(1).plusHours(2), Email.Priority.INFORMATIONAL, "TECH"),
            email(user, "Legal Team", "legal@company.com", "Contract Update: Updated Terms of Service v2.1", "Hi Alex,\n\nWe've updated our Terms of Service and Privacy Policy. Key changes:\n\n1. Data retention policy updated to 90 days (was 180)\n2. AI training data usage clarified - customer data is NOT used\n3. GDPR Article 28 compliance additions\n4. New DPA template for enterprise customers\n\nPlease review and sign the internal acknowledgment by April 30.\n\nLegal Team", now.minusDays(1).plusHours(4), Email.Priority.IMPORTANT, "HR"),
            email(user, "Ben Carter", "b.carter@client-a.com", "Question: Does InboxPilot Support Outlook Integration?", "Hi Alex,\n\nWe're evaluating InboxPilot for our 500-person sales team. A critical requirement is Microsoft Outlook integration via the Graph API.\n\nSpecifically we need:\n- Bi-directional sync\n- Shared mailbox support\n- Calendar event creation from email\n\nIs this on your roadmap? If so, what's the timeline?\n\nThanks,\nBen Carter\nIT Director, Client A", now.minusDays(1).plusHours(6), Email.Priority.IMPORTANT, "CLIENT"),
            email(user, "Staging Environment", "devops@company.com", "Staging Deployment Successful: v2.1.0-beta", "Deployment Report\n\nEnvironment: Staging\nVersion: v2.1.0-beta\nDeploy time: 3m 42s\nStatus: SUCCESS ✅\n\nServices deployed:\n- inboxpilot-backend: v2.1.0-beta\n- inboxpilot-frontend: v2.1.0-beta\n- ai-worker: v1.4.2\n\nHealth checks: All passing\nSmoke tests: 24/24 passed\n\nPromotion to production: Pending manual approval", now.minusDays(2), Email.Priority.INFORMATIONAL, "TECH"),
            email(user, "HR Department", "hr@company.com", "Reminder: Submit Timesheets Before 5PM Today", "Hi Alex,\n\nThis is a friendly reminder to submit your timesheet for the week before 5PM today.\n\nProject codes for this week:\n- INBOX-2024: Core development\n- INBOX-AI: AI feature integration\n- ADMIN-001: Administrative tasks\n\nPortal: timesheets.company.internal\n\nThank you!\nHR Operations", now.minusDays(2).plusHours(2), Email.Priority.INFORMATIONAL, "HR"),
            email(user, "Nina Patel", "n.patel@vendor.com", "Invoice #INV-2024-0892 - Payment Due in 7 Days", "Dear Alex,\n\nPlease find attached Invoice #INV-2024-0892 for services rendered in March 2024.\n\nDetails:\n- AI Consulting Services: $8,500.00\n- Cloud Architecture Review: $3,200.00\n- Subtotal: $11,700.00\n- Tax (18%): $2,106.00\n- Total Due: $13,806.00\n\nDue Date: May 15, 2024\nPayment: Wire transfer or ACH\n\nNina Patel\nVendor Solutions Inc.", now.minusDays(2).plusHours(4), Email.Priority.IMPORTANT, "CLIENT"),
            email(user, "Conference Team", "events@techsummit.io", "Your Talk Proposal Accepted: AI Summit 2024", "Congratulations!\n\nYour talk proposal has been accepted for AI Summit 2024.\n\nTalk: 'Building Production AI SaaS: Lessons from InboxPilot'\nDate: September 15, 2024\nVenue: San Francisco Convention Center\nSlot: 2:30 PM - 3:15 PM (45 minutes)\nExpected audience: 800+\n\nNext steps:\n1. Confirm attendance by May 31\n2. Submit slides by August 30\n3. Join speaker Slack: aisummit.slack.com\n\nCongratulations!\nAI Summit Team", now.minusDays(3), Email.Priority.INFORMATIONAL, "MEETING"),
            email(user, "Database Monitor", "alerts@datadog.com", "Slow Query Alert: Average Query Time > 2000ms", "DataDog Alert\n\nAlert: Slow Database Queries\nDatabase: inboxpilot-prod-db\nTime: " + now.minusDays(3).plusHours(2) + "\n\nTop slow queries:\n1. SELECT * FROM emails WHERE user_id=? (avg: 3,240ms)\n2. COUNT(*) FROM emails GROUP BY priority (avg: 2,890ms)\n\nRecommendation: Add composite indexes on (user_id, priority) and (user_id, timestamp).\n\nThis is impacting dashboard load times for users with large inboxes.", now.minusDays(3).plusHours(2), Email.Priority.IMPORTANT, "TECH"),
            email(user, "Alex Rivera", "a.rivera@startup.io", "Acquisition Interest: Would You Consider a Strategic Partnership?", "Hi Alex,\n\nI'm the CEO of VentureAI, a Series B company focused on enterprise productivity tools. We've been watching InboxPilot's growth closely.\n\nWe believe there's a compelling strategic fit. Our distribution (12,000 enterprise customers) combined with your AI capabilities could be transformative.\n\nI'd love a confidential 30-minute conversation. Would you be available next week?\n\nBest,\nAlex Rivera\nCEO, VentureAI\n(This email is confidential)", now.minusDays(4), Email.Priority.IMPORTANT, "CLIENT")
        );
    }

    private Email email(User user, String sender, String senderEmail, String subject,
                        String body, LocalDateTime timestamp, Email.Priority priority, String category) {
        return Email.builder()
                .user(user)
                .sender(sender)
                .senderEmail(senderEmail)
                .subject(subject)
                .body(body)
                .timestamp(timestamp)
                .priority(priority)
                .category(category)
                .isRead(false)
                .hasReply(false)
                .build();
    }
}
