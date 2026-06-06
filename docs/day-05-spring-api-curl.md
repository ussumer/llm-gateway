# Day 5: Spring HTTP API、健康检查和 curl 调通

Day 5 开始把前几天写的 Java 业务代码接到 HTTP。

前面你已经有了这条纯 Java 链路：

```text
ChatRequest
  -> ProviderRouter
  -> FastMockProvider / SafeMockProvider
  -> ChatResponse
```

今天要把它变成可以被 `curl` 调用的后端接口：

```text
curl
  -> POST /api/chat
  -> ChatController
  -> ProviderRouter
  -> Provider
  -> ChatResponse JSON
```

今天完成后，这个项目才真正从“Java 练习”变成“能被 HTTP 调用的小型后端 MVP”。

## 0. 今天的目标

今天要完成：

- [ ] 理解 `@RestController`
- [ ] 理解 `@GetMapping`
- [ ] 理解 `@PostMapping`
- [ ] 理解 `@RequestBody`
- [ ] 新增 `GET /api/health`
- [ ] 新增 `POST /api/chat`
- [ ] 把 `ProviderRouter` 接到 Controller
- [ ] 用 `curl` 调通正常 fast 路由
- [ ] 用 `curl` 调通 safe 路由
- [ ] 用 `curl` 调通 fallback 演示
- [ ] 写 Controller 测试或至少保留完整 Maven 测试
- [ ] 写 `docs/notes/day05.md`
- [ ] 更新学习日志

## 1. 今天为什么重要

目前项目已有 provider 和 router，但只能在测试里调用。

简历项目不能只停留在：

```text
我写了几个类和单元测试
```

它至少要能做到：

```text
我启动服务，用 curl 发 HTTP 请求，服务返回 JSON。
```

Day 5 就是把“内部代码”暴露成“外部可调用 API”。

## 2. Spring Controller 是什么

Controller 是 HTTP 请求进入 Java 代码的入口。

最小例子：

```java
@RestController
public class HealthController {

    @GetMapping("/api/health")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }
}
```

解释：

```java
@RestController
```

告诉 Spring：这个类是一个 REST API Controller。

```java
@GetMapping("/api/health")
```

告诉 Spring：HTTP GET `/api/health` 请求交给这个方法处理。

```java
return Map.of("status", "UP");
```

Spring 会把返回值转成 JSON：

```json
{
  "status": "UP"
}
```

## 3. POST 和 RequestBody

`GET` 通常用来查询。

`POST` 通常用来提交数据。

LLM chat 请求需要提交 JSON，所以用 POST：

```java
@PostMapping("/api/chat")
public ChatResponse chat(@RequestBody ChatRequest request) {
    return router.route(request);
}
```

关键是：

```java
@RequestBody ChatRequest request
```

它的意思是：

```text
把 HTTP 请求体里的 JSON 转成 ChatRequest 对象。
```

例如 curl 发送：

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

Spring 会尝试转成：

```java
new ChatRequest("fast", List.of(new ChatMessage("user", "hello")))
```

这是你 Day 3 写 record 的意义。

## 4. 今天先用最简单的对象创建方式

严格来说，Spring 项目里应该用 `@Service`、`@Bean`、依赖注入来管理对象。

但你现在还在 Java 0 到 Spring 入门阶段。Day 5 先允许在 Controller 里手动创建 router：

```java
private final ProviderRouter router = new ProviderRouter(
        new FastMockProvider(false),
        new SafeMockProvider()
);
```

这不是最终最佳结构，但它能最快打通端到端链路。

等 curl 调通后，Day 6 再重构成 Spring Bean / Service。

这符合当前原则：

```text
先跑通 MVP，再整理结构。
```

## 5. 新增 ChatController

创建文件：

```text
src/main/java/com/example/llmgateway/api/ChatController.java
```

内容：

```java
package com.example.llmgateway.api;

import com.example.llmgateway.domain.ChatRequest;
import com.example.llmgateway.domain.ChatResponse;
import com.example.llmgateway.provider.FastMockProvider;
import com.example.llmgateway.provider.ProviderRouter;
import com.example.llmgateway.provider.SafeMockProvider;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChatController {

    private final ProviderRouter router = new ProviderRouter(
            new FastMockProvider(false),
            new SafeMockProvider()
    );

    @PostMapping("/api/chat")
    public ChatResponse chat(@RequestBody ChatRequest request) {
        return router.route(request);
    }
}
```

这里还不能演示 fallback，因为 `FastMockProvider(false)` 表示 fast provider 不失败。

为了 curl 演示 fallback，今天可以临时加一个专门的 endpoint。

## 6. 新增 fallback 演示接口

在同一个 `ChatController` 里加：

```java
private final ProviderRouter fallbackDemoRouter = new ProviderRouter(
        new FastMockProvider(true),
        new SafeMockProvider()
);

@PostMapping("/api/chat/fallback-demo")
public ChatResponse fallbackDemo(@RequestBody ChatRequest request) {
    return fallbackDemoRouter.route(request);
}
```

这样：

```text
POST /api/chat
```

用于正常路由。

```text
POST /api/chat/fallback-demo
```

用于演示 fast provider 失败后 fallback 到 safe provider。

这不是最终生产设计，但对 MVP 演示很直接。

后面可以改成配置化：

```text
llm.providers.fast.fail=true
```

## 7. 新增 HealthController

创建文件：

```text
src/main/java/com/example/llmgateway/api/HealthController.java
```

内容：

```java
package com.example.llmgateway.api;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    @GetMapping("/api/health")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }
}
```

这个健康检查很简单，但 MVP 足够。

后面可以换成 Spring Boot Actuator。

## 8. 启动服务

用 Windows PowerShell：

```powershell
Set-Location C:\dev\llm-gateway
$env:JAVA_HOME = "D:\Android_Studio\jbr"
.\mvnw.cmd spring-boot:run
```

看到类似：

```text
Tomcat started on port 8080
Started LlmGatewayApplication
```

说明服务启动了。

保持这个窗口不要关。

## 9. curl 调健康检查

打开另一个 PowerShell：

```powershell
curl.exe http://localhost:8080/api/health
```

期望返回：

```json
{"status":"UP"}
```

## 10. curl 调 fast provider

PowerShell 里执行：

```powershell
curl.exe -X POST http://localhost:8080/api/chat `
  -H "Content-Type: application/json" `
  -d '{\"model\":\"fast\",\"messages\":[{\"role\":\"user\",\"content\":\"hello\"}]}'
```

期望返回类似：

```json
{
  "model": "fast",
  "provider": "FAST",
  "content": "mock response from fast provider"
}
```

如果 PowerShell 引号出问题，可以改用一行：

```powershell
curl.exe -X POST "http://localhost:8080/api/chat" -H "Content-Type: application/json" -d "{\"model\":\"fast\",\"messages\":[{\"role\":\"user\",\"content\":\"hello\"}]}"
```

## 11. curl 调 safe provider

```powershell
curl.exe -X POST "http://localhost:8080/api/chat" -H "Content-Type: application/json" -d "{\"model\":\"unknown\",\"messages\":[{\"role\":\"user\",\"content\":\"hello\"}]}"
```

期望：

```json
{
  "model": "unknown",
  "provider": "SAFE",
  "content": "mock response from safe provider"
}
```

## 12. curl 调 fallback demo

```powershell
curl.exe -X POST "http://localhost:8080/api/chat/fallback-demo" -H "Content-Type: application/json" -d "{\"model\":\"fast\",\"messages\":[{\"role\":\"user\",\"content\":\"hello\"}]}"
```

期望：

```json
{
  "model": "fast",
  "provider": "SAFE",
  "content": "mock response from safe provider"
}
```

这说明：

```text
请求 model 是 fast
正常应该走 FAST
但 fallback-demo 里 FAST provider 被设置成失败
所以最终走了 SAFE
```

这就是 MVP 的失败自动切换演示。

## 13. 今天的代码结构问题

今天我们把 router 直接 new 在 Controller 里：

```java
private final ProviderRouter router = new ProviderRouter(...);
```

这能跑，但不是最终结构。

问题是：

- Controller 知道了太多 provider 创建细节
- 后面配置化不方便
- 测试 Controller 时不容易替换 provider
- 不符合 Spring 依赖注入习惯

Day 6 应该重构成：

```text
ProviderConfig
  -> FastMockProvider bean
  -> SafeMockProvider bean
  -> ProviderRouter bean
  -> ChatController 注入 ProviderRouter
```

今天先接受这个临时设计，因为目标是端到端跑通。

## 14. 建议加 Controller 测试

今天如果精力够，可以加 `ChatControllerTests`。

先不强制。因为你现在更重要的是理解 HTTP 端到端。

如果要写，方向是用 Spring Boot 的 `MockMvc` 或 `TestRestTemplate`。这会引入一点新知识，Day 6 再系统整理更合适。

Day 5 最低验收用 `curl`。

## 15. Day 5 操作清单

按顺序做：

1. 创建 `api` 包
2. 创建 `ChatController`
3. 创建 `HealthController`
4. 跑测试：

```powershell
Set-Location C:\dev\llm-gateway
$env:JAVA_HOME = "D:\Android_Studio\jbr"
.\mvnw.cmd test
```

5. 启动服务：

```powershell
.\mvnw.cmd spring-boot:run
```

6. curl 调 `/api/health`
7. curl 调 `/api/chat` fast
8. curl 调 `/api/chat` unknown
9. curl 调 `/api/chat/fallback-demo`
10. 写 `docs/notes/day05.md`
11. 更新学习日志

## 16. 自测问题

完成后回答：

1. `@RestController` 做了什么？
2. `@GetMapping` 和 `@PostMapping` 的区别是什么？
3. `@RequestBody` 做了什么？
4. JSON 是怎么变成 `ChatRequest` 的？
5. `ChatResponse` 为什么会自动变成 JSON？
6. `/api/chat` 和 `/api/chat/fallback-demo` 有什么区别？
7. 为什么今天把 router 直接 new 在 Controller 里不是最终设计？
8. 为什么 Day 6 要重构成 Spring Bean？
9. 现在这个项目距离 MVP 还差什么？
10. curl 调通为什么比只跑单元测试更接近真实项目？

## 17. Day 5 完成标准

满足这些就算通过：

- [ ] `GET /api/health` curl 返回 `UP`
- [ ] `POST /api/chat` fast 返回 `FAST`
- [ ] `POST /api/chat` unknown 返回 `SAFE`
- [ ] `POST /api/chat/fallback-demo` fast 返回 `SAFE`
- [ ] `.\mvnw.cmd test` 通过
- [ ] 写了 `docs/notes/day05.md`
- [ ] 更新了学习日志

完成 Day 5 后，MVP 的第一条端到端链路就跑通了。

