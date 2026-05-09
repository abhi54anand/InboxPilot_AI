package com.inboxpilot.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inboxpilot.dto.response.AIReplyResponse;
import com.inboxpilot.dto.response.EmailSummaryResponse;
import com.inboxpilot.dto.response.PriorityClassifyResponse;
import com.inboxpilot.entity.AIReply;
import com.inboxpilot.entity.Email;
import com.inboxpilot.entity.EmailSummary;
import com.inboxpilot.repository.AIReplyRepository;
import com.inboxpilot.repository.EmailRepository;
import com.inboxpilot.repository.EmailSummaryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AIService {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    private final AIReplyRepository aiReplyRepository;
    private final EmailSummaryRepository emailSummaryRepository;
    private final EmailRepository emailRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // ─── Reply Suggestions ───────────────────────────────────────────────────

    public AIReplyResponse generateReplies(Email email) {
        Optional<AIReply> cached = aiReplyRepository.findByEmail(email);
        if (cached.isPresent()) {
            AIReply r = cached.get();
            return AIReplyResponse.builder()
                    .id(r.getId()).emailId(email.getId())
                    .professionalReply(r.getProfessionalReply())
                    .conciseReply(r.getConciseReply())
                    .friendlyReply(r.getFriendlyReply())
                    .createdAt(r.getCreatedAt()).cached(true).build();
        }

        String prompt = """
                You are an AI email assistant. Generate exactly 3 reply suggestions for the following email.
                Return ONLY valid JSON with no markdown, no code blocks, just raw JSON.
                Format: {"professional": "...", "concise": "...", "friendly": "..."}
                
                Email Subject: %s
                Email From: %s
                Email Body: %s
                """.formatted(email.getSubject(), email.getSender(), email.getBody());

        String rawResponse = callGemini(prompt);

        try {
            JsonNode json = objectMapper.readTree(extractJson(rawResponse));
            AIReply reply = AIReply.builder()
                    .email(email)
                    .professionalReply(json.path("professional").asText())
                    .conciseReply(json.path("concise").asText())
                    .friendlyReply(json.path("friendly").asText())
                    .build();
            AIReply saved = aiReplyRepository.save(reply);

            email.setHasReply(true);
            emailRepository.save(email);

            return AIReplyResponse.builder()
                    .id(saved.getId()).emailId(email.getId())
                    .professionalReply(saved.getProfessionalReply())
                    .conciseReply(saved.getConciseReply())
                    .friendlyReply(saved.getFriendlyReply())
                    .createdAt(saved.getCreatedAt()).cached(false).build();
        } catch (Exception e) {
            log.error("Failed to parse AI reply response: {}", e.getMessage());
            return getFallbackReplies(email);
        }
    }

    // ─── Summarization ───────────────────────────────────────────────────────

    public EmailSummaryResponse summarizeEmail(Email email) {
        Optional<EmailSummary> cached = emailSummaryRepository.findByEmail(email);
        if (cached.isPresent()) {
            EmailSummary s = cached.get();
            return EmailSummaryResponse.builder()
                    .id(s.getId()).emailId(email.getId())
                    .summaryPoints(parseJsonArray(s.getSummaryPoints()))
                    .actionItems(parseJsonArray(s.getActionItems()))
                    .deadlines(parseJsonArray(s.getDeadlines()))
                    .cached(true).build();
        }

        String prompt = """
                Summarize this email. Return ONLY valid JSON, no markdown, no code blocks.
                Format: {"summaryPoints": ["point1","point2"], "actionItems": ["action1"], "deadlines": ["deadline1"]}
                If none, use empty arrays [].
                
                Subject: %s
                Body: %s
                """.formatted(email.getSubject(), email.getBody());

        String rawResponse = callGemini(prompt);

        try {
            JsonNode json = objectMapper.readTree(extractJson(rawResponse));
            List<String> points = toStringList(json.path("summaryPoints"));
            List<String> actions = toStringList(json.path("actionItems"));
            List<String> deadlines = toStringList(json.path("deadlines"));

            EmailSummary summary = EmailSummary.builder()
                    .email(email)
                    .summaryPoints(objectMapper.writeValueAsString(points))
                    .actionItems(objectMapper.writeValueAsString(actions))
                    .deadlines(objectMapper.writeValueAsString(deadlines))
                    .build();
            EmailSummary saved = emailSummaryRepository.save(summary);

            return EmailSummaryResponse.builder()
                    .id(saved.getId()).emailId(email.getId())
                    .summaryPoints(points).actionItems(actions).deadlines(deadlines)
                    .cached(false).build();
        } catch (Exception e) {
            log.error("Failed to parse AI summary: {}", e.getMessage());
            return getFallbackSummary(email);
        }
    }

    // ─── Priority Classification ──────────────────────────────────────────────

    public PriorityClassifyResponse classifyPriority(Email email) {
        String prompt = """
                Classify this email priority. Return ONLY valid JSON, no markdown.
                Format: {"priority": "URGENT|IMPORTANT|INFORMATIONAL", "reasoning": "brief reason"}
                
                Subject: %s
                Body: %s
                """.formatted(email.getSubject(), email.getBody());

        String rawResponse = callGemini(prompt);

        try {
            JsonNode json = objectMapper.readTree(extractJson(rawResponse));
            String priority = json.path("priority").asText("INFORMATIONAL");
            String reasoning = json.path("reasoning").asText("");

            try {
                Email.Priority p = Email.Priority.valueOf(priority.toUpperCase());
                email.setPriority(p);
                emailRepository.save(email);
            } catch (IllegalArgumentException ignored) {}

            return PriorityClassifyResponse.builder()
                    .emailId(email.getId())
                    .priority(priority)
                    .reasoning(reasoning)
                    .build();
        } catch (Exception e) {
            return PriorityClassifyResponse.builder()
                    .emailId(email.getId())
                    .priority(email.getPriority().name())
                    .reasoning("Classification based on existing data.")
                    .build();
        }
    }

    // ─── Gemini API Call ─────────────────────────────────────────────────────

    private String callGemini(String prompt) {
        if (apiKey == null || apiKey.isBlank() || apiKey.equals("YOUR_GEMINI_API_KEY_HERE")) {
            log.warn("Gemini API key not configured. Using fallback.");
            return null;
        }
        try {
            RestTemplate restTemplate = new RestTemplate();
            String url = apiUrl + "?key=" + apiKey;

            Map<String, Object> body = Map.of(
                "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt))))
            );

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            JsonNode root = objectMapper.readTree(response.getBody());
            return root.path("candidates").get(0).path("content").path("parts").get(0).path("text").asText();
        } catch (Exception e) {
            log.error("Gemini API call failed: {}", e.getMessage());
            return null;
        }
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private String extractJson(String text) {
        if (text == null) return "{}";
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        if (start >= 0 && end > start) return text.substring(start, end + 1);
        return text;
    }

    private List<String> toStringList(JsonNode node) {
        if (node == null || node.isMissingNode() || !node.isArray()) return List.of();
        return objectMapper.convertValue(node, objectMapper.getTypeFactory()
                .constructCollectionType(List.class, String.class));
    }

    private List<String> parseJsonArray(String json) {
        try {
            return Arrays.asList(objectMapper.readValue(json, String[].class));
        } catch (Exception e) {
            return List.of(json);
        }
    }

    private AIReplyResponse getFallbackReplies(Email email) {
        return AIReplyResponse.builder()
                .emailId(email.getId())
                .professionalReply("Thank you for reaching out. I have reviewed your message and will get back to you with a detailed response shortly. Please allow 24-48 hours for a comprehensive reply.")
                .conciseReply("Got it. I'll look into this and respond by EOD.")
                .friendlyReply("Hey! Thanks for the heads up 😊 I'll check this out and get back to you soon. Let me know if there's anything urgent in the meantime!")
                .cached(false).build();
    }

    private EmailSummaryResponse getFallbackSummary(Email email) {
        return EmailSummaryResponse.builder()
                .emailId(email.getId())
                .summaryPoints(List.of("Email received from " + email.getSender(), "Subject: " + email.getSubject()))
                .actionItems(List.of("Review and respond to this email"))
                .deadlines(List.of())
                .cached(false).build();
    }
}
