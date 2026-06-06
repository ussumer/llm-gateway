package com.example.llmgateway.provider;
import com.example.llmgateway.domain.ChatRequest;
import com.example.llmgateway.domain.ChatResponse;
public class ProviderRouter {
    private final LlmProvider fastProvider;
    private final LlmProvider safeProvider;
    public ProviderRouter(LlmProvider fastProvider, LlmProvider safeProvider) {
        this.fastProvider = fastProvider;
        this.safeProvider = safeProvider;
    }
    public ChatResponse route(ChatRequest request) {
        if("fast".equals(request.model())){
            return callWithFallback(fastProvider,safeProvider,request);
        }
        return safeProvider.chat(request);
    }
    private ChatResponse callWithFallback(LlmProvider primaryProvider, LlmProvider secondaryProvider, ChatRequest request) {
        try{
            return primaryProvider.chat(request);
        }catch (RuntimeException ex){
            return secondaryProvider.chat(request);
        }
    }
}
