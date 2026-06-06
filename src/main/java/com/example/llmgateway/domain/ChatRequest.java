package com.example.llmgateway.domain;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record ChatRequest(String requestId, @NotBlank(message = "model is required") String model,@Valid @NotEmpty(message = "messages is required") List<ChatMessage> messages) {
    public ChatRequest withRequestId(String requestId) {
        return new ChatRequest(requestId, model, messages);

    }
}
