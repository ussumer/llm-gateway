package com.example.llmgateway.domain;

import java.util.List;

public record ChatCompletionResponse(String id, String object, String model, ProviderType provider,
                                     List<ChatCompletionChoice> choices, String requestId) {
    public static ChatCompletionResponse from(ChatResponse response) {
        return new ChatCompletionResponse("chatcmpl-" + response.requestId(),
                "chat.completion",
                response.model(),
                response.provider(),
                List.of(new ChatCompletionChoice(0,
                        new ChatMessage("assistant",
                                response.content()),
                        "stop")),
                response.requestId());
    }
}
