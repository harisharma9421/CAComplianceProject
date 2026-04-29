package com.smartca.ai;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatRequestDto {

    @NotBlank
    @Size(max = 4_000)
    private String message;

    /**
     * Optional prior turns. The UI can omit this on first message. The server
     * will prepend the system prompt regardless.
     */
    private List<ChatTurn> history;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChatTurn {
        /** "user" or "assistant". */
        private String role;
        private String content;
    }
}
