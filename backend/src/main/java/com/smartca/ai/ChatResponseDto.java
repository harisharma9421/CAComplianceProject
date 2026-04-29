package com.smartca.ai;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatResponseDto {
    private String reply;
    /** True when the reply came from Groq. False when we served a fallback. */
    private boolean live;
    /** Model that produced the reply, if live. */
    private String model;
}
