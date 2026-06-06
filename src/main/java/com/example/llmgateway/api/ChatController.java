package com.example.llmgateway.api;

import com.example.llmgateway.domain.ChatCompletionResponse;
import com.example.llmgateway.common.RequestIds;
import com.example.llmgateway.domain.ChatRequest;
import com.example.llmgateway.domain.ChatResponse;
import com.example.llmgateway.service.ChatService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

@RestController
public class ChatController {

    private static final Logger log = LoggerFactory.getLogger(ChatController.class);

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/api/chat")
    public ChatResponse chat(@Valid @RequestBody ChatRequest chatRequest) {
        ChatRequest requestWithId = chatRequest.withRequestId(RequestIds.newRequestId());
        log.info("requestId={} model={} endpoint=/api/chat",
                requestWithId.requestId(),
                requestWithId.model());
        return chatService.chat(requestWithId);
    }

    @PostMapping("/api/chat/fallback-demo")
    public ChatResponse fallbackDemo(@Valid @RequestBody ChatRequest chatRequest) {
        ChatRequest requestWithId = chatRequest.withRequestId(RequestIds.newRequestId());
        log.info("requestId={} model={} endpoint=/api/chat/fallback-demo",
                requestWithId.requestId(),
                requestWithId.model());
        return chatService.fallbackDemo(requestWithId);
    }

    @PostMapping("/v1/chat/completions")
    public ChatCompletionResponse chatCompletionResponse(@Valid @RequestBody ChatRequest chatRequest) {
        ChatRequest requestWithId = chatRequest.withRequestId(RequestIds.newRequestId());
        log.info("requestId={} model={} endpoint=/v1/chat/completions",
                requestWithId.requestId(),
                requestWithId.model());
        return ChatCompletionResponse.from(chatService.chat(requestWithId));
    }
}
