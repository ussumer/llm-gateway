# Day 7: 统一错误响应、requestId 日志和最小配置化

Day 7 开始补真正能提升项目含金量的工程能力。

现在项目已经能做到：

```text
curl
  -> ChatController
  -> ChatService
  -> ProviderRouter
  -> Provider
  -> ChatResponse JSON
```

但它还有几个明显的 demo 痕迹：

- 错误响应还是 Spring 默认格式
- 请求没有 requestId，日志里追踪不了某一次请求
- fallback 发生时不容易定位
- provider 行为还写死在 Java 代码里

Day 7 的目标是让项目更像真实后端工程：

```text
请求可追踪
错误格式统一
行为能从 application.yaml 配置
```

## 0. 今天目标

今天完成：

- [ ] 新增 `ErrorResponse`
- [ ] 新增 `GatewayException`
- [ ] 新增 `GlobalExceptionHandler`
- [ ] 新增 `RequestIds`
- [ ] `ChatRequest` 支持携带 `requestId`
- [ ] `ChatResponse` 返回 `requestId`
- [ ] Controller 生成 requestId 并打日志
- [ ] `application.yaml` 新增 `llm.gateway.fast-fail`
- [ ] 新增 `GatewayProperties`
- [ ] 用配置创建 `FastMockProvider`
- [ ] 更新测试
- [ ] curl 正常响应带 requestId
- [ ] curl 非法 JSON 返回统一错误结构

## 1. 先理解 requestId 是什么

requestId 是一次请求的追踪编号。

没有 requestId 时，你只能看到一堆日志：

```text
model=fast
provider failed
fallback safe
response ok
```

但你不知道这些日志是不是同一次请求。

有 requestId 后，同一次请求的日志可以长这样：

```text
requestId=abc model=fast endpoint=/api/chat
requestId=abc route provider=FAST
requestId=abc provider=FAST failed fallback=SAFE
requestId=abc response provider=SAFE
```

这样你可以搜索：

```text
abc
```

找到这次请求的完整路径。

这是 gateway 项目很重要的能力。因为 gateway 经常需要排查：

- 请求进没进来
- 走了哪个模型
- 调了哪个 provider
- 有没有 fallback
- 最后返回了什么错误

## 2. requestId 应该在哪里生成

Day 7 先在 Controller 生成。

原因是：

```text
Controller 是 HTTP 请求刚进入 Java 代码的地方。
```

curl 发来的 JSON 里通常没有 requestId：

```json
{
  "model": "fast",
  "messages": [
    {
      "role": "user",
      "content": "hello"
    }
  ]
}
```

Spring 会把它转成：

```java
ChatRequest chatRequest
```

但此时：

```java
chatRequest.requestId()
```

是 `null`。

所以 Controller 要补上：

```java
ChatRequest requestWithId = chatRequest.withRequestId(RequestIds.newRequestId());
```

之后传下去的就不是原始请求，而是带 requestId 的请求：

```text
ChatController
  -> requestWithId
  -> ChatService
  -> ProviderRouter
  -> Provider
```

## 3. 新增 RequestIds 工具类

创建：

```text
src/main/java/com/example/llmgateway/common/RequestIds.java
```

代码：

```java
package com.example.llmgateway.common;

import java.util.UUID;

public final class RequestIds {

    private RequestIds() {
    }

    public static String newRequestId() {
        return UUID.randomUUID().toString();
    }
}
```

逐段解释。

```java
public final class RequestIds
```

这是一个工具类。`final` 表示这个类不打算被继承。

```java
private RequestIds() {
}
```

构造方法是 `private`，表示外部不能：

```java
new RequestIds()
```

为什么？因为它只是工具类，不需要对象实例。

```java
public static String newRequestId()
```

`static` 表示这个方法属于类本身，可以直接这样调用：

```java
RequestIds.newRequestId()
```

不需要先 `new RequestIds()`。

```java
UUID.randomUUID().toString()
```

生成一个随机 ID 字符串，例如：

```text
f26d4954-85d8-43ff-b04a-7b318a6e1d74
```

## 4. 修改 ChatRequest

现在的 `ChatRequest` 如果是：

```java
public record ChatRequest(String model, List<ChatMessage> messages) {
}
```

改成：

```java
package com.example.llmgateway.domain;

import java.util.List;

public record ChatRequest(String requestId, String model, List<ChatMessage> messages) {

    public ChatRequest withRequestId(String requestId) {
        return new ChatRequest(requestId, model, messages);
    }
}
```

为什么把 requestId 放到 `ChatRequest`？

因为 provider 接口现在是：

```java
ChatResponse chat(ChatRequest request);
```

如果不把 requestId 放进 `ChatRequest`，你可能要把接口改成：

```java
ChatResponse chat(String requestId, ChatRequest request);
```

这样 `LlmProvider`、`FastMockProvider`、`SafeMockProvider`、`ProviderRouter` 都要一起改。

Day 7 为了少改接口，先让 requestId 跟着 `ChatRequest` 往下传。

这个方法：

```java
public ChatRequest withRequestId(String requestId) {
    return new ChatRequest(requestId, model, messages);
}
```

不是修改当前对象。

因为 record 是不可变数据对象。它的字段不能被重新赋值。

所以 `withRequestId` 的意思是：

```text
基于当前请求，创建一个带 requestId 的新请求。
```

## 5. 修改 ChatResponse

现在如果是：

```java
public record ChatResponse(String model, ProviderType provider, String content) {
}
```

改成：

```java
package com.example.llmgateway.domain;

public record ChatResponse(
        String requestId,
        String model,
        ProviderType provider,
        String content
) {
}
```

为什么响应也要带 requestId？

因为用户拿到响应后，可以看到：

```json
{
  "requestId": "f26d...",
  "model": "fast",
  "provider": "FAST",
  "content": "mock response from fast provider"
}
```

如果这次请求有问题，他可以把 requestId 给你。你可以在日志里搜这个 requestId。

## 6. 修改 provider 返回 response

`FastMockProvider` 原来可能是：

```java
return new ChatResponse(
        request.model(),
        ProviderType.FAST,
        "mock response from fast provider"
);
```

现在改成：

```java
return new ChatResponse(
        request.requestId(),
        request.model(),
        ProviderType.FAST,
        "mock response from fast provider"
);
```

`SafeMockProvider` 同理：

```java
return new ChatResponse(
        request.requestId(),
        request.model(),
        ProviderType.SAFE,
        "mock response from safe provider"
);
```

这一步的意义是：

```text
Provider 不生成 requestId。
Provider 只把上游传来的 requestId 原样带回响应。
```

也就是说，requestId 由入口生成，贯穿后续链路。

## 7. SLF4J 日志 API 到底是什么

现在重点讲你问的这坨：

```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

private static final Logger log = LoggerFactory.getLogger(ChatController.class);

log.info(
        "requestId={} model={} endpoint=/api/chat",
        requestWithId.requestId(),
        requestWithId.model()
);
```

### 7.1 SLF4J 是什么

SLF4J 是 Java 日志的统一接口层。

你可以理解成：

```text
你的代码
  -> SLF4J Logger
  -> Spring Boot 默认的 Logback
  -> 控制台输出
```

你在代码里只写：

```java
log.info(...)
```

至于日志最终怎么打印、带不带时间、输出到控制台还是文件，是日志实现和配置负责。

Spring Boot 默认已经带了 SLF4J 和 Logback，所以不用额外加依赖。

### 7.2 Logger 是什么

```java
import org.slf4j.Logger;
```

`Logger` 是一个日志对象接口。

它有很多方法：

```java
log.debug("...");
log.info("...");
log.warn("...");
log.error("...");
```

这些是日志级别。

常用理解：

```text
debug  调试信息，平时不一定打开
info   正常业务信息，比如请求进来了
warn   有异常情况但系统还能继续，比如 fallback 发生
error  严重错误，比如所有 provider 都失败
```

Day 7 在 Controller 里打请求进入日志，所以用：

```java
log.info(...)
```

### 7.3 LoggerFactory 是什么

```java
import org.slf4j.LoggerFactory;
```

`LoggerFactory` 用来创建 `Logger`。

标准写法：

```java
private static final Logger log = LoggerFactory.getLogger(ChatController.class);
```

它的意思是：

```text
创建一个属于 ChatController 的日志器。
```

为什么传：

```java
ChatController.class
```

因为日志输出时可以标记来源类。

你可能会看到类似：

```text
INFO c.e.l.api.ChatController : requestId=... model=fast endpoint=/api/chat
```

这样能知道这条日志来自 `ChatController`。

### 7.4 为什么是 private static final

```java
private static final Logger log = LoggerFactory.getLogger(ChatController.class);
```

拆开：

```text
private
```

只给当前类用。

```text
static
```

这个日志器属于 `ChatController` 这个类，不属于某一个 `ChatController` 对象。

日志器不需要每个对象创建一份。

```text
final
```

赋值后不再换成别的 Logger。

所以这是 Java 后端里非常常见的日志写法。

### 7.5 log.info 里的 `{}` 是什么

```java
log.info(
        "requestId={} model={} endpoint=/api/chat",
        requestWithId.requestId(),
        requestWithId.model()
);
```

`{}` 是占位符。

第一个 `{}` 会被：

```java
requestWithId.requestId()
```

替换。

第二个 `{}` 会被：

```java
requestWithId.model()
```

替换。

最终日志大概是：

```text
requestId=f26d... model=fast endpoint=/api/chat
```

不要写成字符串拼接：

```java
log.info("requestId=" + requestWithId.requestId() + " model=" + requestWithId.model());
```

虽然能用，但日志框架更推荐 `{}` 占位符。

### 7.6 为什么不用 System.out.println

`System.out.println` 太原始。

日志框架可以做：

- 日志级别
- 时间戳
- 类名
- 线程名
- 输出到文件
- 不同环境用不同日志配置

后端项目里正式日志用：

```java
log.info(...)
log.warn(...)
log.error(...)
```

## 8. 修改 ChatController 打日志

完整写法：

```java
package com.example.llmgateway.api;

import com.example.llmgateway.common.RequestIds;
import com.example.llmgateway.domain.ChatRequest;
import com.example.llmgateway.domain.ChatResponse;
import com.example.llmgateway.service.ChatService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChatController {

    private static final Logger log = LoggerFactory.getLogger(ChatController.class);

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/api/chat")
    public ChatResponse chat(@RequestBody ChatRequest chatRequest) {
        ChatRequest requestWithId = chatRequest.withRequestId(RequestIds.newRequestId());

        log.info(
                "requestId={} model={} endpoint=/api/chat",
                requestWithId.requestId(),
                requestWithId.model()
        );

        return chatService.chat(requestWithId);
    }

    @PostMapping("/api/chat/fallback-demo")
    public ChatResponse fallbackDemo(@RequestBody ChatRequest chatRequest) {
        ChatRequest requestWithId = chatRequest.withRequestId(RequestIds.newRequestId());

        log.info(
                "requestId={} model={} endpoint=/api/chat/fallback-demo",
                requestWithId.requestId(),
                requestWithId.model()
        );

        return chatService.fallbackDemo(requestWithId);
    }
}
```

这段做了三件事：

```text
1. 给请求生成 requestId
2. 打一条入口日志
3. 把带 requestId 的请求传给 Service
```

## 9. 统一错误响应是什么

正常响应用 `ChatResponse`。

错误响应用 `ErrorResponse`。

创建：

```text
src/main/java/com/example/llmgateway/common/ErrorResponse.java
```

代码：

```java
package com.example.llmgateway.common;

public record ErrorResponse(String requestId, String code, String message) {
}
```

字段含义：

```text
requestId  这次错误的追踪 ID
code       程序给客户端看的错误码
message    人能读懂的错误描述
```

例如：

```json
{
  "requestId": "f26d...",
  "code": "BAD_REQUEST",
  "message": "Request body is invalid JSON"
}
```

## 10. GatewayException 是什么

创建：

```text
src/main/java/com/example/llmgateway/common/GatewayException.java
```

代码：

```java
package com.example.llmgateway.common;

import org.springframework.http.HttpStatus;

public class GatewayException extends RuntimeException {

    private final String code;
    private final HttpStatus status;

    public GatewayException(String code, String message, HttpStatus status) {
        super(message);
        this.code = code;
        this.status = status;
    }

    public String code() {
        return code;
    }

    public HttpStatus status() {
        return status;
    }
}
```

这表示你项目自己的异常类型。

为什么 `extends RuntimeException`？

因为你希望它能这样抛：

```java
throw new GatewayException(...);
```

并被 Spring 的异常处理器捕获。

字段含义：

```text
code    错误码，比如 PROVIDER_UNAVAILABLE
status  HTTP 状态码，比如 502 Bad Gateway
message 错误描述，存在 RuntimeException 的 message 里
```

## 11. GlobalExceptionHandler 是什么

创建：

```text
src/main/java/com/example/llmgateway/common/GlobalExceptionHandler.java
```

代码：

```java
package com.example.llmgateway.common;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(GatewayException.class)
    public ResponseEntity<ErrorResponse> handleGatewayException(GatewayException ex) {
        return ResponseEntity
                .status(ex.status())
                .body(new ErrorResponse(RequestIds.newRequestId(), ex.code(), ex.getMessage()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleInvalidJson(HttpMessageNotReadableException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(
                        RequestIds.newRequestId(),
                        "BAD_REQUEST",
                        "Request body is invalid JSON"
                ));
    }
}
```

逐个解释。

```java
@RestControllerAdvice
```

表示这是全局 REST 异常处理器。

Controller 里如果发生异常，Spring 可以把异常交给这里处理。

```java
@ExceptionHandler(GatewayException.class)
```

表示：

```text
如果抛出 GatewayException，就用这个方法处理。
```

```java
ResponseEntity<ErrorResponse>
```

表示你要自己控制：

```text
HTTP 状态码
响应 body
```

```java
.status(ex.status())
```

设置 HTTP 状态码。

```java
.body(new ErrorResponse(...))
```

设置 JSON 响应体。

```java
@ExceptionHandler(HttpMessageNotReadableException.class)
```

这个异常通常出现在：

```text
请求体 JSON 格式错误，Spring/Jackson 读不懂。
```

也就是你之前 curl 出现 400 的那类问题。

## 12. 最小配置化

现在 provider 是否失败写死在 Java 里：

```java
new FastMockProvider(false)
```

配置化的意思是，把这个值放到 `application.yaml`。

修改：

```text
src/main/resources/application.yaml
```

加：

```yaml
llm:
  gateway:
    fast-fail: false
```

意思是：

```text
llm.gateway.fast-fail = false
```

## 13. GatewayProperties 是什么

创建：

```text
src/main/java/com/example/llmgateway/config/GatewayProperties.java
```

代码：

```java
package com.example.llmgateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "llm.gateway")
public record GatewayProperties(boolean fastFail) {
}
```

这段意思是：

```text
把 application.yaml 里 llm.gateway 开头的配置绑定到 GatewayProperties。
```

`fast-fail` 会绑定到 Java 里的：

```java
fastFail()
```

因为 Spring Boot 会把 kebab-case：

```text
fast-fail
```

映射到 camelCase：

```text
fastFail
```

## 14. 在 ProviderConfig 启用配置绑定

在 `ProviderConfig` 上加：

```java
@EnableConfigurationProperties(GatewayProperties.class)
```

完整形态：

```java
@Configuration
@EnableConfigurationProperties(GatewayProperties.class)
public class ProviderConfig {
}
```

需要 import：

```java
import org.springframework.boot.context.properties.EnableConfigurationProperties;
```

然后修改 `fastMockProvider`：

```java
@Bean
public FastMockProvider fastMockProvider(GatewayProperties properties) {
    return new FastMockProvider(properties.fastFail());
}
```

这表示：

```text
FastMockProvider 是否失败，不再写死在 Java 代码里。
它从 application.yaml 的 llm.gateway.fast-fail 读取。
```

## 15. 测试怎么改

Day 7 会改两个核心 record：

```java
ChatRequest
ChatResponse
```

所以旧测试一定会编译失败。不要慌，这不是逻辑坏了，而是构造参数变了。

原来：

```java
new ChatRequest(model, messages)
new ChatResponse(model, provider, content)
```

现在：

```java
new ChatRequest(requestId, model, messages)
new ChatResponse(requestId, model, provider, content)
```

测试要按文件分三类改。

### 15.1 修改 DomainModelTests

`DomainModelTests` 是测 domain record 本身的。

所以这里可以直接用固定的 requestId：

```java
"test-request-id"
```

#### ChatRequest 测试

原来可能是：

```java
ChatMessage message = new ChatMessage("user", "hello");
ChatRequest request = new ChatRequest("fast", List.of(message));

assertEquals("fast", request.model());
assertEquals(1, request.messages().size());
assertEquals("hello", request.messages().getFirst().content());
```

改成：

```java
ChatMessage message = new ChatMessage("user", "hello");
ChatRequest request = new ChatRequest("test-request-id", "fast", List.of(message));

assertEquals("test-request-id", request.requestId());
assertEquals("fast", request.model());
assertEquals(1, request.messages().size());
assertEquals("hello", request.messages().getFirst().content());
```

#### withRequestId 测试

建议新增一个测试，专门证明 `withRequestId` 的行为：

```java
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
```

这个测试说明：

```text
原始请求没有 requestId
调用 withRequestId 后得到一个新请求
新请求带 requestId
model 和 messages 保持不变
```

#### ChatResponse 测试

原来可能是：

```java
ChatResponse response = new ChatResponse(
        "fast",
        ProviderType.FAST,
        "mock response"
);
```

新：

```java
ChatResponse response = new ChatResponse(
        "test-request-id",
        "fast",
        ProviderType.FAST,
        "mock response"
);

assertEquals("test-request-id", response.requestId());
assertEquals("fast", response.model());
assertEquals(ProviderType.FAST, response.provider());
assertEquals("mock response", response.content());
```

### 15.2 修改 ProviderRouterTests

`ProviderRouterTests` 是直接测 router/provider，不经过 Controller。

所以这里不会自动生成 requestId。你应该在 helper 方法里手动给固定 requestId。

原来：

```java
private ChatRequest request(String model) {
    return new ChatRequest(
            model,
            List.of(new ChatMessage("user", "hello"))
    );
}
```

改成：

```java
private ChatRequest request(String model) {
    return new ChatRequest(
            "test-request-id",
            model,
            List.of(new ChatMessage("user", "hello"))
    );
}
```

然后每个测试都可以补一行：

```java
assertEquals("test-request-id", response.requestId());
```

例如：

```java
@Test
void routesFastModelToFastProvider() {
    ProviderRouter router = new ProviderRouter(
            new FastMockProvider(false),
            new SafeMockProvider()
    );

    ChatResponse response = router.route(request("fast"));

    assertEquals("test-request-id", response.requestId());
    assertEquals(ProviderType.FAST, response.provider());
    assertEquals("mock response from fast provider", response.content());
}
```

fallback 测试也一样：

```java
@Test
void fallsBackToSafeProviderWhenFastProviderFails() {
    ProviderRouter router = new ProviderRouter(
            new FastMockProvider(true),
            new SafeMockProvider()
    );

    ChatResponse response = router.route(request("fast"));

    assertEquals("test-request-id", response.requestId());
    assertEquals(ProviderType.SAFE, response.provider());
    assertEquals("mock response from safe provider", response.content());
}
```

这里测的是：

```text
requestId 从 ChatRequest 进入 router/provider
最后原样出现在 ChatResponse
```

### 15.3 修改 ChatControllerTests

`ChatControllerTests` 和 router 测试不同。

Controller 的职责是：

```text
收到 requestId 为 null 的 HTTP 请求对象
生成新的 requestId
把带 requestId 的请求传给 service
返回带 requestId 的 response
```

所以测试传入的 request 可以是：

```java
new ChatRequest(null, model, messages)
```

返回时不要断言具体 UUID，因为每次都不同。

应该断言：

```java
assertNotNull(response.requestId());
```

需要 import：

```java
import static org.junit.jupiter.api.Assertions.assertNotNull;
```

helper 方法改成：

```java
private ChatRequest request(String model) {
    return new ChatRequest(
            null,
            model,
            List.of(new ChatMessage("user", "hello"))
    );
}
```

fast 测试：

```java
@Test
void chatReturnsFastProviderForFastModel() {
    ChatController controller = controller();

    ChatResponse response = controller.chat(request("fast"));

    assertNotNull(response.requestId());
    assertEquals("fast", response.model());
    assertEquals(ProviderType.FAST, response.provider());
    assertEquals("mock response from fast provider", response.content());
}
```

unknown 测试：

```java
@Test
void chatReturnsSafeProviderForUnknownModel() {
    ChatController controller = controller();

    ChatResponse response = controller.chat(request("unknown"));

    assertNotNull(response.requestId());
    assertEquals("unknown", response.model());
    assertEquals(ProviderType.SAFE, response.provider());
    assertEquals("mock response from safe provider", response.content());
}
```

fallback demo 测试：

```java
@Test
void fallbackDemoReturnsSafeProviderForFastModel() {
    ChatController controller = controller();

    ChatResponse response = controller.fallbackDemo(request("fast"));

    assertNotNull(response.requestId());
    assertEquals("fast", response.model());
    assertEquals(ProviderType.SAFE, response.provider());
    assertEquals("mock response from safe provider", response.content());
}
```

### 15.4 测试规则总结

记住这条规则：

```text
直接测 domain/router/provider/service：
  自己传固定 requestId，比如 "test-request-id"
  然后 assertEquals("test-request-id", response.requestId())

测 controller：
  传 null requestId
  因为 controller 会生成
  然后 assertNotNull(response.requestId())
```

如果跑测试时报：

```text
constructor ChatRequest cannot be applied to given types
```

或者：

```text
constructor ChatResponse cannot be applied to given types
```

意思就是还有地方在用旧构造参数。

## 16. curl 验证

正常请求：

```powershell
curl.exe -X POST http://localhost:8080/api/chat `
  -H "Content-Type: application/json" `
  -d '{\"model\":\"fast\",\"messages\":[{\"role\":\"user\",\"content\":\"hello\"}]}'
```

期望多一个 requestId：

```json
{
  "requestId": "...",
  "model": "fast",
  "provider": "FAST",
  "content": "mock response from fast provider"
}
```

非法 JSON：

```powershell
curl.exe -X POST http://localhost:8080/api/chat `
  -H "Content-Type: application/json" `
  -d '{model:fast}'
```

期望不再是 Spring 默认错误，而是：

```json
{
  "requestId": "...",
  "code": "BAD_REQUEST",
  "message": "Request body is invalid JSON"
}
```

## 17. Day 7 完成标准

- [ ] `ErrorResponse` 存在
- [ ] `GatewayException` 存在
- [ ] `GlobalExceptionHandler` 存在
- [ ] `RequestIds` 存在
- [ ] `ChatRequest` 有 requestId 和 `withRequestId`
- [ ] `ChatResponse` 返回 requestId
- [ ] Controller 生成 requestId
- [ ] Controller 用 SLF4J 打入口日志
- [ ] `application.yaml` 有 `llm.gateway.fast-fail`
- [ ] `GatewayProperties` 存在
- [ ] `ProviderConfig` 使用 `GatewayProperties`
- [ ] `.\mvnw.cmd test` 通过
- [ ] curl 正常响应带 requestId
- [ ] curl 非法 JSON 返回统一错误结构
- [ ] 写 `docs/notes/day07.md`
- [ ] 更新学习日志
