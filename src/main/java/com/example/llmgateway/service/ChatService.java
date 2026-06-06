package com.example.llmgateway.service;

import com.example.llmgateway.domain.ChatRequest;
import com.example.llmgateway.domain.ChatResponse;
import com.example.llmgateway.provider.ProviderRouter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private final ProviderRouter router;
    private final ProviderRouter fallbackDemoRouter;

    public ChatService(
            ProviderRouter router,
            @Qualifier("fallbackDemoRouter") ProviderRouter fallbackDemoRouter
    ) {
        this.router = router;
        this.fallbackDemoRouter = fallbackDemoRouter;
    }

    public ChatResponse chat(ChatRequest request) {
        return router.route(request);
    }

    public ChatResponse fallbackDemo(ChatRequest request) {
        return fallbackDemoRouter.route(request);
    }
}
