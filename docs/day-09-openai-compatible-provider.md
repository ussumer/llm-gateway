# Day 9: OpenAI-compatible Provider 适配器、配置和超时

Day 8 你已经把外部 REST 表面推进到了：

```text
GET  /v1/models
POST /v1/chat/completions
请求校验
统一错误响应
OpenAI-style response wrapper
```

Day 9 开始进入路线图 Phase 3：Provider Adapter Layer。

今天的重点不是把真实 OpenAI API 一次性接通，而是先把“外部 provider 细节隔离在 adapter 里”这件事做清楚。

固定协作方式不变：

```text
我写学习指导和验收标准
你自己一步一步实现代码
遇到错误贴出来，我帮你定位
```

## 0. 今天目标

今天完成：

- [ ] 理解 provider adapter 是什么
- [ ] 理解为什么 gateway 不应该在 Controller 里直接调外部 API
- [ ] 扩展 `ProviderType`，增加 `OPENAI_COMPATIBLE`
- [ ] 扩展 `GatewayProperties`，加入 openai-compatible provider 配置
- [ ] 在 `application.yaml` 添加 base URL、API key、model、timeout 配置
- [ ] 新增 `OpenAiCompatibleProvider`
- [ ] 使用 Spring `RestClient` 发 HTTP 请求
- [ ] 配置 connect timeout 和 read timeout
- [ ] 把外部 OpenAI-style 响应转换成内部 `ChatResponse`
- [ ] 把 provider HTTP 错误转换成 `GatewayException`
- [ ] 在 `ProviderConfig` 里创建 `RestClient` 和 provider bean
- [ ] 暂时不让主路由默认走真实 provider
- [ ] 写 provider 单元测试或 slice 测试
- [ ] 手动用 mock 配置验证结构
- [ ] 写 `docs/notes/day09.md`
- [ ] 更新学习日志

今天完成后，你要能解释：

- provider adapter 为什么能降低耦合
- `RestClient` 是什么
- base URL、API key、timeout 为什么要配置化
- 外部 API response 为什么要转换成内部 `ChatResponse`
- 为什么今天不直接把所有请求都切到真实 provider

## 1. 今天不做什么

今天不要做：

- 不做 streaming
- 不做 retry
- 不做 API key 鉴权
- 不做 rate limiting
- 不做数据库
- 不在代码里硬编码真实 API key
- 不强制依赖真实 OpenAI 账号
- 不把 `/api/chat` 和 mock provider 删除

原因：

```text
Day 9 的目标是 provider adapter 的结构。
真实调用成功只是加分项，不是今天的核心验收。
```

## 2. Provider Adapter 是什么

现在内部链路是：

```text
Controller
  -> ChatService
  -> ProviderRouter
  -> FastMockProvider / SafeMockProvider
```

mock provider 是假的，但它已经有一个好设计：

```java
public interface LlmProvider {
    ProviderType providerType();
    ChatResponse chat(ChatRequest request);
}
```

Day 9 要新增一个 provider：

```text
OpenAiCompatibleProvider
```

它也实现 `LlmProvider`：

```java
public class OpenAiCompatibleProvider implements LlmProvider {
}
```

这样 Controller 和 ChatService 不需要知道：

```text
外部 URL 是什么
API key 放在哪个 header
OpenAI response 长什么样
HTTP 超时怎么处理
外部错误怎么转内部错误
```

这些都关在 provider adapter 里。

这就是 adapter 的价值。

## 3. 先扩展 ProviderType

打开：

```text
src/main/java/com/example/llmgateway/domain/ProviderType.java
```

现在有：

```java
FAST("mock-fast-provider"),
SAFE("mock-safe-provider");
```

增加：

```java
OPENAI_COMPATIBLE("openai-compatible-provider");
```

注意 enum 逗号和分号：

```java
FAST("mock-fast-provider"),
SAFE("mock-safe-provider"),
OPENAI_COMPATIBLE("openai-compatible-provider");
```

然后更新 `DomainModelTests`，证明：

```java
assertEquals("openai-compatible-provider", ProviderType.OPENAI_COMPATIBLE.providerName());
```

## 4. 扩展 GatewayProperties

现在配置类大概是：

```java
@ConfigurationProperties(prefix = "llm.gateway")
public record GatewayProperties(boolean fastFail) {
}
```

Day 9 要加入外部 provider 配置。

建议结构：

```java
package com.example.llmgateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "llm.gateway")
public record GatewayProperties(
        boolean fastFail,
        OpenAiCompatible openAiCompatible
) {
    public record OpenAiCompatible(
            String baseUrl,
            String apiKey,
            String model,
            Duration connectTimeout,
            Duration readTimeout
    ) {
    }
}
```

这里第一次出现 nested record。

你可以理解成：

```text
GatewayProperties 是总配置
OpenAiCompatible 是里面的一组子配置
```

为什么 timeout 用 `Duration`？

因为配置里可以写：

```yaml
connect-timeout: 2s
read-timeout: 10s
```

Spring Boot 可以绑定成 Java 的：

```java
Duration
```

## 5. 修改 application.yaml

打开：

```text
src/main/resources/application.yaml
```

改成类似：

```yaml
spring:
  application:
    name: llm-gateway

llm:
  gateway:
    fast-fail: false
    open-ai-compatible:
      base-url: https://api.openai.com
      api-key: ${OPENAI_API_KEY:}
      model: gpt-4o-mini
      connect-timeout: 2s
      read-timeout: 20s
```

注意：

```yaml
api-key: ${OPENAI_API_KEY:}
```

意思是：

```text
优先读环境变量 OPENAI_API_KEY
如果没有，就用空字符串
```

不要把真实 API key 写进 `application.yaml`。

## 6. 外部请求和响应 DTO

今天可以先在 provider 包里放几个小 record。

新增：

```text
src/main/java/com/example/llmgateway/provider/OpenAiChatRequest.java
```

代码：

```java
package com.example.llmgateway.provider;

import com.example.llmgateway.domain.ChatMessage;

import java.util.List;

public record OpenAiChatRequest(String model, List<ChatMessage> messages) {
}
```

新增：

```text
src/main/java/com/example/llmgateway/provider/OpenAiChatResponse.java
```

代码：

```java
package com.example.llmgateway.provider;

import com.example.llmgateway.domain.ChatMessage;

import java.util.List;

public record OpenAiChatResponse(List<OpenAiChoice> choices) {

    public record OpenAiChoice(ChatMessage message) {
    }
}
```

这是最小版本，只拿：

```text
choices[0].message.content
```

今天不处理 usage、created、id、finish_reason。

原因：

```text
先把 provider adapter 调通，再逐步补协议字段。
```

## 7. 新增 OpenAiCompatibleProvider

新增：

```text
src/main/java/com/example/llmgateway/provider/OpenAiCompatibleProvider.java
```

代码骨架：

```java
package com.example.llmgateway.provider;

import com.example.llmgateway.common.GatewayException;
import com.example.llmgateway.domain.ChatRequest;
import com.example.llmgateway.domain.ChatResponse;
import com.example.llmgateway.domain.ProviderType;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

public class OpenAiCompatibleProvider implements LlmProvider {

    private final RestClient restClient;
    private final String apiKey;
    private final String model;

    public OpenAiCompatibleProvider(RestClient restClient, String apiKey, String model) {
        this.restClient = restClient;
        this.apiKey = apiKey;
        this.model = model;
    }

    @Override
    public ProviderType providerType() {
        return ProviderType.OPENAI_COMPATIBLE;
    }

    @Override
    public ChatResponse chat(ChatRequest request) {
        try {
            OpenAiChatResponse response = restClient.post()
                    .uri("/v1/chat/completions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", "Bearer " + apiKey)
                    .body(new OpenAiChatRequest(model, request.messages()))
                    .retrieve()
                    .body(OpenAiChatResponse.class);

            String content = extractContent(response);

            return new ChatResponse(
                    request.requestId(),
                    request.model(),
                    ProviderType.OPENAI_COMPATIBLE,
                    content
            );
        } catch (RestClientException ex) {
            throw new GatewayException(
                    "PROVIDER_ERROR",
                    "OpenAI-compatible provider request failed",
                    HttpStatus.BAD_GATEWAY
            );
        }
    }

    private String extractContent(OpenAiChatResponse response) {
        if (response == null || response.choices() == null || response.choices().isEmpty()) {
            throw new GatewayException(
                    "PROVIDER_ERROR",
                    "OpenAI-compatible provider returned no choices",
                    HttpStatus.BAD_GATEWAY
            );
        }

        return response.choices().getFirst().message().content();
    }
}
```

先理解几个点。

```java
RestClient
```

是 Spring 提供的同步 HTTP client。

```java
.uri("/v1/chat/completions")
```

这里拼在 base URL 后面。

```java
.header("Authorization", "Bearer " + apiKey)
```

OpenAI-compatible API 通常用这个 header 传 key。

```java
.body(new OpenAiChatRequest(model, request.messages()))
```

把内部 `ChatRequest` 转成外部 provider 需要的请求体。

```java
.body(OpenAiChatResponse.class)
```

把外部 JSON 响应转回 Java record。

## 8. 配置 RestClient timeout

打开：

```text
src/main/java/com/example/llmgateway/config/ProviderConfig.java
```

添加 import：

```java
import com.example.llmgateway.provider.OpenAiCompatibleProvider;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
```

新增 bean：

```java
@Bean
public OpenAiCompatibleProvider openAiCompatibleProvider(GatewayProperties properties) {
    GatewayProperties.OpenAiCompatible config = properties.openAiCompatible();

    SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
    requestFactory.setConnectTimeout(config.connectTimeout());
    requestFactory.setReadTimeout(config.readTimeout());

    RestClient restClient = RestClient.builder()
            .baseUrl(config.baseUrl())
            .requestFactory(requestFactory)
            .build();

    return new OpenAiCompatibleProvider(
            restClient,
            config.apiKey(),
            config.model()
    );
}
```

今天先不要把它接入主 router。

原因：

```text
如果默认路由立刻走真实 provider，
没有 API key 时你的基本测试和 curl 会变得不稳定。
```

Day 9 的验收先证明：

```text
OpenAiCompatibleProvider 能创建
能把请求发到正确路径
能解析 provider 响应
能在失败时抛 GatewayException
```

## 9. 关于 API key 为空

今天有两种选择。

简单版：

```text
即使 apiKey 为空，也创建 provider。
只有真正调用它时才失败。
```

严格版：

```text
如果 apiKey 为空，调用 provider 时主动抛 GatewayException。
```

建议 Day 9 先做严格版，在 `chat` 方法开头加：

```java
if (apiKey == null || apiKey.isBlank()) {
    throw new GatewayException(
            "PROVIDER_CONFIG_ERROR",
            "OpenAI-compatible provider API key is not configured",
            HttpStatus.BAD_GATEWAY
    );
}
```

这样你能解释：

```text
配置错误和外部 HTTP 错误是两类问题。
```

但注意：如果测试要验证 HTTP 调用，就需要传一个假的非空 key，比如：

```text
test-api-key
```

## 10. Provider 测试怎么写

Day 9 重点是 provider adapter，所以建议先写 provider 单元测试，而不是 Controller 测试。

Spring 提供了：

```text
MockRestServiceServer
```

它可以拦截 `RestClient` 的请求，不需要真的访问外网。

新增：

```text
src/test/java/com/example/llmgateway/provider/OpenAiCompatibleProviderTests.java
```

测试骨架：

```java
package com.example.llmgateway.provider;

import com.example.llmgateway.domain.ChatMessage;
import com.example.llmgateway.domain.ChatRequest;
import com.example.llmgateway.domain.ChatResponse;
import com.example.llmgateway.domain.ProviderType;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.http.HttpMethod.POST;

class OpenAiCompatibleProviderTests {

    @Test
    void chatCallsOpenAiCompatibleEndpointAndMapsResponse() {
        RestClient.Builder builder = RestClient.builder()
                .baseUrl("https://example.test");

        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        RestClient restClient = builder.build();

        OpenAiCompatibleProvider provider = new OpenAiCompatibleProvider(
                restClient,
                "test-api-key",
                "gpt-test"
        );

        server.expect(once(), requestTo("https://example.test/v1/chat/completions"))
                .andExpect(method(POST))
                .andExpect(header("Authorization", "Bearer test-api-key"))
                .andRespond(withSuccess("""
                        {
                          "choices": [
                            {
                              "message": {
                                "role": "assistant",
                                "content": "hello from provider"
                              }
                            }
                          ]
                        }
                        """, MediaType.APPLICATION_JSON));

        ChatResponse response = provider.chat(new ChatRequest(
                "test-request-id",
                "fast",
                List.of(new ChatMessage("user", "hello"))
        ));

        assertEquals("test-request-id", response.requestId());
        assertEquals("fast", response.model());
        assertEquals(ProviderType.OPENAI_COMPATIBLE, response.provider());
        assertEquals("hello from provider", response.content());

        server.verify();
    }
}
```

这个测试证明：

```text
provider 发 POST
URL 对
Authorization header 对
响应能转成 ChatResponse
```

## 11. 再写一个错误测试

同一个测试类里加：

```java
@Test
void chatThrowsGatewayExceptionWhenProviderReturnsError() {
    RestClient.Builder builder = RestClient.builder()
            .baseUrl("https://example.test");

    MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    RestClient restClient = builder.build();

    OpenAiCompatibleProvider provider = new OpenAiCompatibleProvider(
            restClient,
            "test-api-key",
            "gpt-test"
    );

    server.expect(once(), requestTo("https://example.test/v1/chat/completions"))
            .andRespond(withBadRequest());

    GatewayException ex = assertThrows(GatewayException.class, () -> provider.chat(new ChatRequest(
            "test-request-id",
            "fast",
            List.of(new ChatMessage("user", "hello"))
    )));

    assertEquals("PROVIDER_ERROR", ex.code());
    assertEquals(HttpStatus.BAD_GATEWAY, ex.status());

    server.verify();
}
```

需要补 import：

```java
import com.example.llmgateway.common.GatewayException;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withBadRequest;
```

## 12. 配置绑定测试

Day 9 还要证明 `application.yaml` 能绑定到 `GatewayProperties`。

新增：

```text
src/test/java/com/example/llmgateway/config/GatewayPropertiesTests.java
```

用 Spring Boot 上下文测试：

```java
package com.example.llmgateway.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class GatewayPropertiesTests {

    @Autowired
    private GatewayProperties properties;

    @Test
    void bindsOpenAiCompatibleProviderProperties() {
        assertEquals(false, properties.fastFail());
        assertEquals("https://api.openai.com", properties.openAiCompatible().baseUrl());
        assertEquals("gpt-4o-mini", properties.openAiCompatible().model());
        assertEquals(Duration.ofSeconds(2), properties.openAiCompatible().connectTimeout());
        assertEquals(Duration.ofSeconds(20), properties.openAiCompatible().readTimeout());
    }
}
```

如果你不想让测试依赖真实 `application.yaml`，可以用：

```java
@SpringBootTest(properties = {
        "llm.gateway.fast-fail=false",
        "llm.gateway.open-ai-compatible.base-url=https://example.test",
        "llm.gateway.open-ai-compatible.api-key=test-api-key",
        "llm.gateway.open-ai-compatible.model=gpt-test",
        "llm.gateway.open-ai-compatible.connect-timeout=2s",
        "llm.gateway.open-ai-compatible.read-timeout=20s"
})
```

这个方式更独立。

## 13. 先不接入 ProviderRouter

Day 9 很容易想一步到位：

```text
model=openai 就走 OpenAiCompatibleProvider
```

但建议今天先不要做。

原因：

```text
一旦接进主 router，Controller 测试、curl、fallback 都要重新考虑。
```

今天先把 provider adapter 独立测稳。

Day 10 可以做：

```text
ProviderRouter 支持 model=openai
配置 primary provider
fallback 到 safe
```

## 14. 可选挑战：加一个 /api/chat/openai-demo

如果你今天状态很好，可以额外做一个 demo endpoint，但不是必须。

思路：

```text
ChatController
  -> ChatService.openAiDemo(...)
  -> OpenAiCompatibleProvider.chat(...)
```

但注意：这会把 provider 直接注入 service，结构会比今天复杂。

建议 Day 9 先不做，Day 10 再考虑。

## 15. 手动验证

今天不要求真实调用 OpenAI。

如果你想测试配置能启动：

```powershell
Set-Location C:\dev\llm-gateway
$env:JAVA_HOME = "D:\Android_Studio\jbr"
.\mvnw.cmd test
```

如果你想真实调用，必须先设置环境变量：

```powershell
$env:OPENAI_API_KEY = "你的真实 key"
```

然后你还需要有一个入口会调用 `OpenAiCompatibleProvider`。Day 9 默认不接路由，所以真实 curl 不是必需验收。

## 16. 完成标准

Day 9 完成标准：

- [ ] `ProviderType` 增加 `OPENAI_COMPATIBLE`
- [ ] `GatewayProperties` 增加 `openAiCompatible` 子配置
- [ ] `application.yaml` 增加 base URL、API key、model、timeout
- [ ] 新增 `OpenAiChatRequest`
- [ ] 新增 `OpenAiChatResponse`
- [ ] 新增 `OpenAiCompatibleProvider`
- [ ] provider 使用 `RestClient`
- [ ] provider 设置 Authorization header
- [ ] provider 把外部响应转换成内部 `ChatResponse`
- [ ] provider 对 HTTP 错误抛 `GatewayException`
- [ ] `ProviderConfig` 能创建 `OpenAiCompatibleProvider`
- [ ] 新增 provider 测试，证明 URL/header/response mapping
- [ ] 新增错误测试，证明 provider 错误会转成 `GatewayException`
- [ ] 新增配置绑定测试
- [ ] Windows PowerShell 下 `.\mvnw.cmd test` 通过
- [ ] 写 `docs/notes/day09.md`
- [ ] 更新 `docs/learning-log.md`

## 17. 学习笔记问题

写 `docs/notes/day09.md` 时回答：

```text
1. provider adapter 是什么？
2. 为什么 Controller 不应该直接调用外部 LLM API？
3. RestClient 的 baseUrl 有什么作用？
4. Authorization header 是怎么加上的？
5. 为什么 API key 要来自环境变量或配置，而不是写死在 Java 代码里？
6. connect timeout 和 read timeout 有什么区别？
7. 为什么外部 OpenAI response 要转换成内部 ChatResponse？
8. GatewayException 在 provider adapter 里起什么作用？
9. MockRestServiceServer 为什么可以避免真实访问外网？
10. 为什么 Day 9 暂时不把 OpenAiCompatibleProvider 接入 ProviderRouter？
```

## 18. 常见错误

```text
Cannot resolve symbol RestClient
```

确认你用的是 Spring Boot 3.x，并且已经有 `spring-boot-starter-web`。

```text
Cannot resolve symbol MockRestServiceServer
```

确认测试代码在 `src/test/java`，并且有 `spring-boot-starter-test`。

```text
No qualifying bean of type GatewayProperties
```

检查 `ProviderConfig` 上是否还有：

```java
@EnableConfigurationProperties(GatewayProperties.class)
```

```text
NullPointerException: properties.openAiCompatible() is null
```

检查 `application.yaml` 层级是否正确：

```yaml
llm:
  gateway:
    open-ai-compatible:
```

不要写成：

```yaml
llm:
  open-ai-compatible:
```

```text
Expected request to ... but got ...
```

检查 `baseUrl` 和 `.uri("/v1/chat/completions")` 是否拼对。

```text
Header Authorization expected ...
```

检查是否写成：

```java
.header("Authorization", "Bearer " + apiKey)
```

而不是只传了 apiKey。

