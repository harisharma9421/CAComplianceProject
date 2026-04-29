package com.smartca.ai;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.smartca.config.AppProperties;
import jakarta.annotation.PostConstruct;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Thin wrapper around Groq's OpenAI-compatible /chat/completions endpoint.
 *
 * <p>Auth: Bearer ${app.ai.groq.api-key}. Times out quickly so a slow upstream
 * can't stall HTTP threads; caller surfaces a fallback reply on failure.</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GroqClient {

    private final AppProperties appProperties;
    private WebClient webClient;

    @PostConstruct
    void init() {
        AppProperties.Ai.Groq cfg = appProperties.getAi().getGroq();
        this.webClient = WebClient.builder()
                .baseUrl(cfg.getBaseUrl())
                .defaultHeader("User-Agent", "SmartCA-backend/1.0")
                .build();
        log.info("Groq client initialised: model={} baseUrl={} apiKeyConfigured={}",
                cfg.getModel(), cfg.getBaseUrl(),
                cfg.getApiKey() != null && !cfg.getApiKey().isBlank());
    }

    public boolean isConfigured() {
        String k = appProperties.getAi().getGroq().getApiKey();
        return k != null && !k.isBlank();
    }

    public String complete(String systemPrompt, List<ChatRequestDto.ChatTurn> history,
                           String userMessage) {
        AppProperties.Ai.Groq cfg = appProperties.getAi().getGroq();
        if (!isConfigured()) {
            throw new GroqException("Groq API key not configured");
        }

        List<Message> msgs = new ArrayList<>();
        msgs.add(new Message("system", systemPrompt));
        if (history != null) {
            for (ChatRequestDto.ChatTurn t : history) {
                if (t == null || t.getContent() == null || t.getContent().isBlank()) continue;
                String role = "assistant".equalsIgnoreCase(t.getRole()) ? "assistant" : "user";
                msgs.add(new Message(role, t.getContent()));
            }
        }
        msgs.add(new Message("user", userMessage));

        ChatRequest body = new ChatRequest();
        body.setModel(cfg.getModel());
        body.setMessages(msgs);
        body.setMaxTokens(cfg.getMaxTokens());
        body.setTemperature(cfg.getTemperature());

        try {
            ChatResponse res = webClient.post()
                    .uri("/chat/completions")
                    .header("Authorization", "Bearer " + cfg.getApiKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, resp -> resp.bodyToMono(String.class)
                            .defaultIfEmpty("")
                            .flatMap(b -> Mono.<Throwable>error(new GroqException(
                                    "Groq HTTP " + resp.statusCode().value() + ": "
                                            + (b.length() > 200 ? b.substring(0, 200) : b)))))
                    .bodyToMono(ChatResponse.class)
                    .timeout(Duration.ofMillis(cfg.getTimeoutMs()))
                    .retryWhen(Retry.backoff(1, Duration.ofMillis(400))
                            .filter(t -> !(t instanceof GroqException))) // retry only network errors
                    .block();

            if (res == null || res.getChoices() == null || res.getChoices().isEmpty()) {
                throw new GroqException("Empty response from Groq");
            }
            String content = res.getChoices().get(0).getMessage().getContent();
            return content != null ? content.trim() : "";
        } catch (WebClientResponseException e) {
            log.warn("Groq call failed ({}): {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new GroqException("Groq error: " + e.getStatusCode().value());
        } catch (GroqException ge) {
            throw ge;
        } catch (Exception e) {
            log.warn("Groq call failed: {}", e.toString());
            throw new GroqException(e.getMessage() != null ? e.getMessage() : "Groq call failed");
        }
    }

    // ─── OpenAI-compatible wire models ─────────────────────────────────────

    @Data
    static class Message {
        private String role;
        private String content;
        Message() {}
        Message(String role, String content) { this.role = role; this.content = content; }
    }

    @Data
    static class ChatRequest {
        private String model;
        private List<Message> messages;
        @JsonProperty("max_tokens") private Integer maxTokens;
        private Double temperature;
    }

    @Data
    static class ChatResponse {
        private List<Choice> choices;

        @Data
        static class Choice {
            private Integer index;
            private Message message;
            @JsonProperty("finish_reason") private String finishReason;
        }
    }
}
