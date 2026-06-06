package com.example.llmgateway.domain;

import jakarta.validation.constraints.NotBlank;

public record ChatMessage(@NotBlank(message = "role is required") String role,
                          @NotBlank(message = "content is required") String content) {
}
