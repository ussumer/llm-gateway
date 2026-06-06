package com.example.llmgateway.domain;

public enum ProviderType {
    FAST("mock-fast-provider"),
    SAFE("mock-safe-provider");

    private final String providerName;

    ProviderType(String providerName) {
        this.providerName = providerName;
    }

    public String providerName() {
        return providerName;
    }
}