package com.example.llmgateway.provider;

import com.example.llmgateway.domain.ChatRequest;
import com.example.llmgateway.domain.ChatResponse;
import com.example.llmgateway.domain.ProviderType;

public interface LlmProvider {

    ProviderType providerType();

    ChatResponse chat(ChatRequest request);
}