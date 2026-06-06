package com.example.llmgateway.provider;

import com.example.llmgateway.domain.ChatRequest;
import com.example.llmgateway.domain.ChatResponse;
import com.example.llmgateway.domain.ProviderType;

public class FastMockProvider implements LlmProvider {

    private final boolean fail;

    public FastMockProvider(boolean fail) {
        this.fail = fail;
    }

    @Override
    public ProviderType providerType() {
        return ProviderType.FAST;
    }

    @Override
    public ChatResponse chat(ChatRequest request) {
        if (fail) {
            throw new IllegalStateException("fast provider failed");
        }

        return new ChatResponse(
                request.requestId(),
                request.model(),
                ProviderType.FAST,
                "mock response from fast provider"
        );
    }
}