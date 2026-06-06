package com.example.llmgateway.api;

import com.example.llmgateway.domain.ChatMessage;
import com.example.llmgateway.domain.ChatRequest;
import com.example.llmgateway.domain.ChatResponse;
import com.example.llmgateway.domain.ProviderType;
import com.example.llmgateway.provider.FastMockProvider;
import com.example.llmgateway.provider.ProviderRouter;
import com.example.llmgateway.provider.SafeMockProvider;
import com.example.llmgateway.service.ChatService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

import static org.junit.jupiter.api.Assertions.assertNotNull;
class ChatControllerTests {

    @Test
    void chatReturnsFastProviderForFastModel() {
        ChatController controller = controller();

        ChatResponse response = controller.chat(request("fast"));

        assertNotNull(response.requestId());
        assertEquals("fast", response.model());
        assertEquals(ProviderType.FAST, response.provider());
        assertEquals("mock response from fast provider", response.content());
    }

    @Test
    void chatReturnsSafeProviderForUnknownModel() {
        ChatController controller = controller();

        ChatResponse response = controller.chat(request("unknown"));

        assertNotNull(response.requestId());
        assertEquals("unknown", response.model());
        assertEquals(ProviderType.SAFE, response.provider());
        assertEquals("mock response from safe provider", response.content());
    }

    @Test
    void fallbackDemoReturnsSafeProviderForFastModel() {
        ChatController controller = controller();

        ChatResponse response = controller.fallbackDemo(request("fast"));

        assertNotNull(response.requestId());
        assertEquals("fast", response.model());
        assertEquals(ProviderType.SAFE, response.provider());
        assertEquals("mock response from safe provider", response.content());
    }

    private ChatController controller() {
        SafeMockProvider safeProvider = new SafeMockProvider();

        ProviderRouter router = new ProviderRouter(new FastMockProvider(false), safeProvider);

        ProviderRouter fallbackDemoRouter = new ProviderRouter(new FastMockProvider(true), safeProvider);

        ChatService chatService = new ChatService(router, fallbackDemoRouter);

        return new ChatController(chatService);
    }

    private ChatRequest request(String model) {
        return new ChatRequest(null,model, List.of(new ChatMessage("user", "hello")));
    }
}