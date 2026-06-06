package com.example.llmgateway.config;

import com.example.llmgateway.provider.FastMockProvider;
import com.example.llmgateway.provider.ProviderRouter;
import com.example.llmgateway.provider.SafeMockProvider;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
@EnableConfigurationProperties(GatewayProperties.class)
public class ProviderConfig {

    @Bean
    public FastMockProvider fastMockProvider(GatewayProperties properties) {
        return new FastMockProvider(properties.fastFail());
    }

    @Bean
    public SafeMockProvider safeMockProvider() {
        return new SafeMockProvider();
    }

    @Bean
    @Primary
    public ProviderRouter providerRouter(
            FastMockProvider fastMockProvider,
            SafeMockProvider safeMockProvider
    ) {
        return new ProviderRouter(fastMockProvider, safeMockProvider);
    }

    @Bean
    public ProviderRouter fallbackDemoRouter(SafeMockProvider safeMockProvider) {
        return new ProviderRouter(
                new FastMockProvider(true),
                safeMockProvider
        );
    }
}
