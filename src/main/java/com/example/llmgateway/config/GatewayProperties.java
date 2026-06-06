package com.example.llmgateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
@ConfigurationProperties(prefix = "llm.gateway")
public record GatewayProperties (boolean fastFail){
}
