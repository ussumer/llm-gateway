package com.example.llmgateway.domain;

import com.example.llmgateway.common.RequestIds;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DomainModelTests {
    @Test
    void providerTypeHasProviderName() {
        assertEquals("mock-fast-provider", ProviderType.FAST.providerName());
        assertEquals("mock-safe-provider", ProviderType.SAFE.providerName());
    }

    @Test
    void chatMessageStoresRoleAndContent() {
        ChatMessage message = new ChatMessage("user", "hello");

        assertEquals("user", message.role());
        assertEquals("hello", message.content());
    }

    @Test
    void chatRequestStoresModelAndMessages() {
        ChatMessage message = new ChatMessage("user", "hello");
        ChatRequest request = new ChatRequest("test-request-id", "fast", List.of(message));
        assertEquals("test-request-id", request.requestId());
        assertEquals("fast", request.model());
        assertEquals(1, request.messages().size());
        assertEquals("hello", request.messages().getFirst().content());
    }

    @Test
    void chatResponseStoresModelProviderAndContent() {
        ChatResponse response = new ChatResponse(
                RequestIds.newRequestId(),
                "fast",
                ProviderType.FAST,
                "mock response"
        );

        assertEquals("fast", response.model());
        assertEquals(ProviderType.FAST, response.provider());
        assertEquals("mock response", response.content());
    }

    @Test
    void chatRequestCanCreateCopyWithRequestId() {
        ChatRequest request = new ChatRequest(
                null,
                "fast",
                List.of(new ChatMessage("user", "hello"))
        );

        ChatRequest requestWithId = request.withRequestId("test-request-id");

        assertEquals("test-request-id", requestWithId.requestId());
        assertEquals("fast", requestWithId.model());
        assertEquals("hello", requestWithId.messages().getFirst().content());
    }
}
