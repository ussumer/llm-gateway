package com.example.llmgateway.provider;
import com.example.llmgateway.domain.ChatRequest;
import com.example.llmgateway.domain.ChatResponse;
import com.example.llmgateway.domain.ProviderType;
public class SafeMockProvider implements LlmProvider{
    @Override
    public ProviderType providerType(){
        return ProviderType.SAFE ;
    }
    @Override
    public ChatResponse chat(ChatRequest request){
        return new ChatResponse(
                request.requestId(), 
                request.model(),
                ProviderType.SAFE,
                "mock response from safe provider"
        );
    }
}
