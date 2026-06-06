package com.example.llmgateway.provider;
import com.example.llmgateway.domain.ChatMessage;
import com.example.llmgateway.domain.ChatRequest;
import com.example.llmgateway.domain.ChatResponse;
import com.example.llmgateway.domain.ProviderType;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
public class ProviderRouterTests {
   @Test
   public void routesFastModelToFastProvider() {
       ProviderRouter router =new ProviderRouter(
               new FastMockProvider(false),
               new SafeMockProvider()
       );
       ChatResponse response = router.route(request("fast"));
       assertEquals(ProviderType.FAST,response.provider());
       assertEquals("mock response from fast provider", response.content());
   }
   @Test
   public void routesUnknownModelToFastProvider()
   {
       ProviderRouter router =new ProviderRouter(
               new FastMockProvider(false),
               new SafeMockProvider()
       );
       ChatResponse response = router.route(request("unknow"));
       assertEquals(ProviderType.SAFE,response.provider());
       assertEquals("mock response from safe provider", response.content());
   }
   @Test
   public void fallBackToSafeProviderWhenFastProviderFails()
   {
       ProviderRouter router =new ProviderRouter(
               new FastMockProvider(true),
               new SafeMockProvider()
       );
       ChatResponse response = router.route(request("fast"));
       assertEquals(ProviderType.SAFE,response.provider());
       assertEquals("mock response from safe provider", response.content());
   }
   private ChatRequest request(String model) {
       return new ChatRequest(
               "test-request-id",
               model,
               List.of(new ChatMessage("user","hello"))
       );
   }
}
