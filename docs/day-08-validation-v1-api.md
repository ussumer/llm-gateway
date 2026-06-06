# Day 8: 请求校验、模型列表和 OpenAI 风格入口

Day 8 开始从 Milestone 01 的最小闭环，进入路线图里的 Phase 2：Spring Boot REST Foundation。

今天不是让助手替你写功能代码。固定协作方式是：

```text
我写学习指导和步骤
你按步骤自己实现
你遇到编译错误或理解卡点，再把错误贴出来
我帮你定位和解释
```

Day 8 的强度会比前几天高一点，因为它要把项目从：

```text
学习用 /api/chat
```

推进到：

```text
更像真实 LLM Gateway 的 /v1/models
更像 OpenAI API 的 /v1/chat/completions
请求字段缺失时返回清楚的 400 错误
```

但今天仍然不接真实 LLM API，不做鉴权，不做限流，不做数据库。

## 0. 今天目标

今天完成：

- [ ] 确认当前方向文档
- [ ] 理解为什么要做请求校验
- [ ] 添加 Spring Validation 依赖
- [ ] 给 `ChatRequest` 加校验注解
- [ ] 给 `ChatMessage` 加校验注解
- [ ] 在 Controller 参数上启用 `@Valid`
- [ ] 让校验失败走统一 `ErrorResponse`
- [ ] 新增 `GET /v1/models`
- [ ] 新增最小 OpenAI 风格 `POST /v1/chat/completions`
- [ ] 写测试证明新接口和错误响应
- [ ] 用 curl 手动验收
- [ ] 写 `docs/notes/day08.md`
- [ ] 更新 `docs/learning-log.md`

今天完成后，你要能解释：

- 为什么后端不能相信请求体一定合法
- `@NotBlank`、`@NotEmpty`、`@Valid` 分别做什么
- Controller、Service、Provider 的边界有没有被破坏
- `/api/chat` 和 `/v1/chat/completions` 的区别
- 为什么先做 mock OpenAI-style，而不是直接接真实 OpenAI API

## 1. 先确认固定方向

每次开新功能前，先看这三个文件：

```text
AGENTS.md
README.md
docs/learning-roadmap.md
```

你要记住当前项目方向：

```text
这是一个 Java 学习 + 简历项目。
最终目标是 LLM Gateway。
现在优先做小而清楚的 MVP。
每个阶段都要能解释、能测试、能 curl 验证。
```

协作规则也固定了：

```text
默认由助手写学习方案和实现指导。
你自己一步一步写代码。
除非你明确说“你来改代码”，助手不直接替你实现功能代码。
```

## 2. 为什么 Day 8 做请求校验

现在的 `/api/chat` 可以接收这样的请求：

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

但如果用户发：

```json
{
  "model": "",
  "messages": []
}
```

或者：

```json
{
  "messages": [
    {
      "role": "",
      "content": ""
    }
  ]
}
```

后端不应该假装正常处理。

真实后端要尽早拒绝坏请求：

```text
HTTP 400 Bad Request
统一 ErrorResponse
明确说明哪个字段不合法
```

这就是请求校验。

## 3. 添加 Validation 依赖

打开：

```text
pom.xml
```

在 `spring-boot-starter-web` 后面添加：

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
```

为什么要加它？

因为 `@NotBlank`、`@NotEmpty`、`@Valid` 这些校验能力来自 Jakarta Validation。Spring Boot Web 不会默认帮你加入完整校验 starter。

加完后先跑一次测试：

```powershell
Set-Location C:\dev\llm-gateway
$env:JAVA_HOME = "D:\Android_Studio\jbr"
.\mvnw.cmd test
```

如果依赖下载或编译失败，先不要继续写后面代码，先解决依赖问题。

## 4. 给 ChatMessage 加字段校验

打开：

```text
src/main/java/com/example/llmgateway/domain/ChatMessage.java
```

现在大概是：

```java
public record ChatMessage(String role, String content) {
}
```

改成：

```java
package com.example.llmgateway.domain;

import jakarta.validation.constraints.NotBlank;

public record ChatMessage(
        @NotBlank(message = "role is required") String role,
        @NotBlank(message = "content is required") String content
) {
}
```

解释：

```java
@NotBlank
```

表示这个字符串不能是：

```text
null
""
"   "
```

为什么 `role` 和 `content` 都要校验？

因为 LLM chat message 至少要知道：

```text
谁说的
说了什么
```

## 5. 给 ChatRequest 加字段校验

打开：

```text
src/main/java/com/example/llmgateway/domain/ChatRequest.java
```

现在大概是：

```java
public record ChatRequest(String requestId, String model, List<ChatMessage> messages) {
    public ChatRequest withRequestId(String requestId) {
        return new ChatRequest(requestId, model, messages);
    }
}
```

改成：

```java
package com.example.llmgateway.domain;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record ChatRequest(
        String requestId,
        @NotBlank(message = "model is required") String model,
        @Valid @NotEmpty(message = "messages is required") List<ChatMessage> messages
) {
    public ChatRequest withRequestId(String requestId) {
        return new ChatRequest(requestId, model, messages);
    }
}
```

重点理解这三个：

```java
@NotBlank
```

用于字符串，要求不是空白。

```java
@NotEmpty
```

用于集合，要求不是 `null`，并且至少有一个元素。

```java
@Valid
```

告诉 Spring：

```text
校验 messages 这个 List 时，不要只看 List 本身，
也要继续校验里面每一个 ChatMessage。
```

如果没有 `@Valid`，`messages` 里面的 `role`、`content` 可能不会继续校验。

## 6. 在 Controller 里启用校验

只给 record 字段加注解还不够。

你还要告诉 Spring：

```text
这个请求体要执行校验。
```

打开：

```text
src/main/java/com/example/llmgateway/api/ChatController.java
```

添加 import：

```java
import jakarta.validation.Valid;
```

把：

```java
public ChatResponse chat(@RequestBody ChatRequest chatRequest)
```

改成：

```java
public ChatResponse chat(@Valid @RequestBody ChatRequest chatRequest)
```

fallback demo 也一样：

```java
public ChatResponse fallbackDemo(@Valid @RequestBody ChatRequest chatRequest)
```

这里的含义是：

```text
先把 JSON 转成 ChatRequest
然后执行 ChatRequest 上的校验注解
校验通过才进入方法体
校验失败直接抛出 MethodArgumentNotValidException
```

注意：校验失败时，Controller 方法体不会执行，所以不会生成你在方法体里写的业务 requestId。

这就是为什么错误响应里要由异常处理器重新生成一个 requestId。

## 7. 处理校验异常

Day 7 已经有：

```text
GlobalExceptionHandler
ErrorResponse
```

现在要让校验失败也走统一错误格式。

打开：

```text
src/main/java/com/example/llmgateway/common/GlobalExceptionHandler.java
```

新增 import：

```java
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.Comparator;
import java.util.stream.Collectors;
```

新增方法：

```java
@ExceptionHandler(MethodArgumentNotValidException.class)
public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
    String message = ex.getBindingResult().getFieldErrors().stream()
            .sorted(Comparator.comparing(FieldError::getField))
            .map(error -> error.getField() + ": " + error.getDefaultMessage())
            .distinct()
            .collect(Collectors.joining("; "));

    if (message.isBlank()) {
        message = "Request body failed validation";
    }

    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(new ErrorResponse(RequestIds.newRequestId(), "VALIDATION_ERROR", message));
}
```

这个方法先不用追求完全背下来，但要理解流程：

```text
拿到所有字段错误
按字段名排序，保证测试输出稳定
拼成一条 message
返回 400 + ErrorResponse
```

为什么要排序？

因为校验错误的顺序不一定每次都稳定。测试里如果要断言完整 message，排序能减少不必要的波动。

## 8. 先写一个校验测试

今天开始要写一点 Spring MVC 集成测试。

新增测试文件：

```text
src/test/java/com/example/llmgateway/api/ChatApiValidationTests.java
```

代码骨架：

```java
package com.example.llmgateway.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ChatApiValidationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void chatRejectsEmptyModelAndMessages() throws Exception {
        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "model": "",
                                  "messages": []
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.requestId").exists())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value("messages: messages is required; model: model is required"));
    }
}
```

你需要理解：

```java
@SpringBootTest
```

启动 Spring Boot 测试上下文。

```java
@AutoConfigureMockMvc
```

让测试可以用 `MockMvc` 模拟 HTTP 请求。

```java
mockMvc.perform(...)
```

不用真的启动 8080 端口，也能测试 Controller。

跑测试：

```powershell
.\mvnw.cmd test
```

这一步通过后，再继续 `/v1`。

## 9. 为什么要做 /v1/models

OpenAI 风格 API 里通常有：

```text
GET /v1/models
```

它告诉客户端：

```text
当前服务支持哪些 model
```

今天先返回 mock 模型列表：

```json
{
  "object": "list",
  "data": [
    {
      "id": "fast",
      "object": "model",
      "owned_by": "llm-gateway"
    },
    {
      "id": "safe",
      "object": "model",
      "owned_by": "llm-gateway"
    }
  ]
}
```

注意 `owned_by` 是 JSON 字段名，不是 Java 推荐字段名。

Java 里通常写：

```java
ownedBy
```

然后用 Jackson 注解转成 JSON 里的：

```json
"owned_by"
```

## 10. 新增模型响应 record

新增：

```text
src/main/java/com/example/llmgateway/domain/ModelInfo.java
```

代码：

```java
package com.example.llmgateway.domain;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ModelInfo(
        String id,
        String object,
        @JsonProperty("owned_by") String ownedBy
) {
}
```

新增：

```text
src/main/java/com/example/llmgateway/domain/ModelListResponse.java
```

代码：

```java
package com.example.llmgateway.domain;

import java.util.List;

public record ModelListResponse(String object, List<ModelInfo> data) {
}
```

这里要理解：

```java
@JsonProperty("owned_by")
```

意思是：

```text
Java 字段名叫 ownedBy
JSON 输出字段名叫 owned_by
```

## 11. 新增 ModelController

新增：

```text
src/main/java/com/example/llmgateway/api/ModelController.java
```

代码：

```java
package com.example.llmgateway.api;

import com.example.llmgateway.domain.ModelInfo;
import com.example.llmgateway.domain.ModelListResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ModelController {

    @GetMapping("/v1/models")
    public ModelListResponse models() {
        return new ModelListResponse(
                "list",
                List.of(
                        new ModelInfo("fast", "model", "llm-gateway"),
                        new ModelInfo("safe", "model", "llm-gateway")
                )
        );
    }
}
```

这里先把模型列表写死。

为什么可以先写死？

因为 Day 8 的目标是理解 REST API 结构，不是做动态 provider 注册。

## 12. 给 /v1/models 写测试

新增测试文件：

```text
src/test/java/com/example/llmgateway/api/ModelControllerTests.java
```

代码：

```java
package com.example.llmgateway.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ModelControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void modelsReturnsModelList() throws Exception {
        mockMvc.perform(get("/v1/models"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.object").value("list"))
                .andExpect(jsonPath("$.data[0].id").value("fast"))
                .andExpect(jsonPath("$.data[0].object").value("model"))
                .andExpect(jsonPath("$.data[0].owned_by").value("llm-gateway"))
                .andExpect(jsonPath("$.data[1].id").value("safe"));
    }
}
```

重点看这一行：

```java
jsonPath("$.data[0].owned_by")
```

它证明 `@JsonProperty("owned_by")` 生效了。

## 13. 为什么要做 /v1/chat/completions

现在项目已经有：

```text
POST /api/chat
```

这是学习接口，返回：

```json
{
  "requestId": "...",
  "model": "fast",
  "provider": "FAST",
  "content": "mock response from fast provider"
}
```

但真实 LLM Gateway 通常要暴露 OpenAI 风格入口：

```text
POST /v1/chat/completions
```

最小响应可以像这样：

```json
{
  "id": "chatcmpl-...",
  "object": "chat.completion",
  "model": "fast",
  "provider": "FAST",
  "choices": [
    {
      "index": 0,
      "message": {
        "role": "assistant",
        "content": "mock response from fast provider"
      },
      "finish_reason": "stop"
    }
  ],
  "requestId": "..."
}
```

这还不是完整 OpenAI 协议。

今天只做最小可解释版本：

```text
请求仍然复用 ChatRequest
内部仍然调用 ChatService
响应包装成 OpenAI-style choices
```

## 14. 新增 ChatCompletionChoice

新增：

```text
src/main/java/com/example/llmgateway/domain/ChatCompletionChoice.java
```

代码：

```java
package com.example.llmgateway.domain;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ChatCompletionChoice(
        int index,
        ChatMessage message,
        @JsonProperty("finish_reason") String finishReason
) {
}
```

这里再次用到：

```java
@JsonProperty("finish_reason")
```

因为 Java 里写 `finishReason`，JSON 里更接近 OpenAI 风格的是 `finish_reason`。

## 15. 新增 ChatCompletionResponse

新增：

```text
src/main/java/com/example/llmgateway/domain/ChatCompletionResponse.java
```

代码：

```java
package com.example.llmgateway.domain;

import java.util.List;

public record ChatCompletionResponse(
        String id,
        String object,
        String model,
        ProviderType provider,
        List<ChatCompletionChoice> choices,
        String requestId
) {
    public static ChatCompletionResponse from(ChatResponse response) {
        return new ChatCompletionResponse(
                "chatcmpl-" + response.requestId(),
                "chat.completion",
                response.model(),
                response.provider(),
                List.of(new ChatCompletionChoice(
                        0,
                        new ChatMessage("assistant", response.content()),
                        "stop"
                )),
                response.requestId()
        );
    }
}
```

重点理解这个方法：

```java
public static ChatCompletionResponse from(ChatResponse response)
```

它的作用是：

```text
把内部响应 ChatResponse
转换成外部 API 响应 ChatCompletionResponse
```

这是一种很常见的后端做法：

```text
内部模型不一定等于外部协议模型。
```

## 16. 在 ChatController 增加 /v1/chat/completions

打开：

```text
src/main/java/com/example/llmgateway/api/ChatController.java
```

添加 import：

```java
import com.example.llmgateway.domain.ChatCompletionResponse;
```

新增方法：

```java
@PostMapping("/v1/chat/completions")
public ChatCompletionResponse chatCompletions(@Valid @RequestBody ChatRequest chatRequest) {
    ChatRequest requestWithId = chatRequest.withRequestId(RequestIds.newRequestId());
    log.info("requestId={} model={} endpoint=/v1/chat/completions", requestWithId.requestId(), requestWithId.model());
    return ChatCompletionResponse.from(chatService.chat(requestWithId));
}
```

注意这里不要复制粘贴后忘记 endpoint 日志。

三个入口现在分别是：

```text
POST /api/chat
POST /api/chat/fallback-demo
POST /v1/chat/completions
```

它们都应该：

```text
生成 requestId
打日志
调用 ChatService
```

## 17. 给 /v1/chat/completions 写测试

可以在 `ChatControllerTests` 里新增，也可以单独建：

```text
src/test/java/com/example/llmgateway/api/ChatCompletionControllerTests.java
```

建议单独建，避免一个测试类太杂。

代码骨架：

```java
package com.example.llmgateway.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ChatCompletionControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void chatCompletionsReturnsOpenAiStyleResponse() throws Exception {
        mockMvc.perform(post("/v1/chat/completions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "model": "fast",
                                  "messages": [
                                    {
                                      "role": "user",
                                      "content": "hello"
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.object").value("chat.completion"))
                .andExpect(jsonPath("$.model").value("fast"))
                .andExpect(jsonPath("$.provider").value("FAST"))
                .andExpect(jsonPath("$.requestId").exists())
                .andExpect(jsonPath("$.choices[0].index").value(0))
                .andExpect(jsonPath("$.choices[0].message.role").value("assistant"))
                .andExpect(jsonPath("$.choices[0].message.content").value("mock response from fast provider"))
                .andExpect(jsonPath("$.choices[0].finish_reason").value("stop"));
    }
}
```

这个测试证明：

```text
/v1/chat/completions 存在
响应结构是 OpenAI-style
内部仍然走 fast provider
requestId 仍然存在
```

## 18. 手动 curl 验收

先启动项目：

```powershell
Set-Location C:\dev\llm-gateway
$env:JAVA_HOME = "D:\Android_Studio\jbr"
.\mvnw.cmd spring-boot:run
```

验证模型列表：

```powershell
curl.exe http://localhost:8080/v1/models
```

预期看到：

```json
{
  "object": "list",
  "data": [
    {
      "id": "fast",
      "object": "model",
      "owned_by": "llm-gateway"
    },
    {
      "id": "safe",
      "object": "model",
      "owned_by": "llm-gateway"
    }
  ]
}
```

验证 chat completions：

```powershell
curl.exe -X POST http://localhost:8080/v1/chat/completions `
  -H "Content-Type: application/json" `
  -d '{ "model": "fast", "messages": [ { "role": "user", "content": "hello" } ] }'
```

预期重点：

```text
object = chat.completion
model = fast
provider = FAST
choices[0].message.role = assistant
requestId 存在
```

验证校验失败：

```powershell
curl.exe -X POST http://localhost:8080/v1/chat/completions `
  -H "Content-Type: application/json" `
  -d '{ "model": "", "messages": [] }'
```

预期重点：

```text
HTTP 400
code = VALIDATION_ERROR
message 里能看到 model 和 messages 的错误
requestId 存在
```

## 19. 今天不要做什么

今天不要做：

- 不接真实 OpenAI API
- 不加 API key
- 不加 rate limiting
- 不做 streaming
- 不做数据库
- 不把 `/api/chat` 删除
- 不为了 OpenAI 协议一次性补全所有字段

原因：

```text
Day 8 的目标是 REST 表面和请求校验。
真实 provider、鉴权、限流、streaming 都是后面阶段。
```

## 20. 完成标准

Day 8 完成标准：

- [ ] `spring-boot-starter-validation` 已添加
- [ ] `ChatRequest` 校验 `model` 和 `messages`
- [ ] `ChatMessage` 校验 `role` 和 `content`
- [ ] Controller 请求体参数使用 `@Valid`
- [ ] 校验失败返回 `ErrorResponse`
- [ ] `GET /v1/models` 返回 fast 和 safe
- [ ] `POST /v1/chat/completions` 返回 OpenAI-style choices
- [ ] 新增测试覆盖校验失败
- [ ] 新增测试覆盖 `/v1/models`
- [ ] 新增测试覆盖 `/v1/chat/completions`
- [ ] Windows PowerShell 下 `.\mvnw.cmd test` 通过
- [ ] curl 手动验证三个场景
- [ ] 写 `docs/notes/day08.md`
- [ ] 更新 `docs/learning-log.md`

## 21. 学习笔记问题

写 `docs/notes/day08.md` 时回答：

```text
1. @NotBlank 和 @NotEmpty 有什么区别？
2. @Valid 放在 List<ChatMessage> 前面有什么作用？
3. 为什么校验失败时 Controller 方法体不会继续执行？
4. MethodArgumentNotValidException 是哪里来的？
5. @JsonProperty("owned_by") 解决了什么问题？
6. /api/chat 和 /v1/chat/completions 的区别是什么？
7. 为什么 ChatCompletionResponse.from(ChatResponse response) 是一个转换方法？
8. 今天的代码里，哪些是内部业务模型，哪些是外部 API 协议模型？
```

## 22. 如果测试失败，先看这里

常见错误：

```text
package jakarta.validation... does not exist
```

说明 validation starter 没加成功，或者 Maven 依赖还没刷新。

```text
No validator could be found
```

通常是注解用错类型，比如把 `@NotBlank` 用在 List 上。

```text
expected VALIDATION_ERROR but was BAD_REQUEST
```

说明请求没有走校验异常，可能是 JSON 格式本身坏了，或者 `@Valid` 没加到 Controller 参数上。

```text
No value at JSON path "$.data[0].owned_by"
```

说明 `@JsonProperty("owned_by")` 没加，或者字段名写错。

```text
404 for /v1/chat/completions
```

说明 Controller 没加对应 `@PostMapping`，或者路径拼错。

处理顺序：

```text
先看编译错误
再看测试失败的 expected/actual
最后再看 curl 输出
```

