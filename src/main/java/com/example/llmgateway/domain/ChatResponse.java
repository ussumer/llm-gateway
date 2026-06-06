package com.example.llmgateway.domain;

public record ChatResponse(String requestId, String model, ProviderType provider,String content) {
    
}
