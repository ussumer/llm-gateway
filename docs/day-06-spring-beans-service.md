# Day 6: Spring Bean、依赖注入和 Service 分层

Day 5 你已经把 HTTP 入口打通了：

```text
curl
  -> ChatController
  -> ProviderRouter
  -> Provider
  -> ChatResponse JSON
```

但 Day 5 的代码有一个明显的临时设计：

```java
private final ProviderRouter router = new ProviderRouter(
        new FastMockProvider(false),
        new SafeMockProvider()
);
```

这能跑，但不是一个像样的 Spring 后端结构。Day 6 要做的事情是把这些手动 `new` 出来的对象交给 Spring 管理，并引入 `ChatService`。

## 0. 今天的目标

今天要完成：

- [ ] 理解 Spring Bean 是什么
- [ ] 理解依赖注入是什么
- [ ] 理解 `@Service`
- [ ] 理解 `@Configuration` 和 `@Bean`
- [ ] 新增 `ChatService`
- [ ] 新增 `ProviderConfig`
- [ ] `ChatController` 不再手动创建 `ProviderRouter`
- [ ] `ProviderRouter` 由 Spring 注入给 `ChatService`
- [ ] `ChatService` 由 Spring 注入给 `ChatController`
- [ ] 保持 curl 行为不变
- [ ] `.\mvnw.cmd test` 通过

今天不是加新功能，而是整理结构。

## 1. 为什么 Day 5 的写法不够好

Day 5 里 Controller 直接创建对象：

```java
private final ProviderRouter router = new ProviderRouter(
        new FastMockProvider(false),
        new SafeMockProvider()
);
```

问题是：

- Controller 知道 provider 怎么创建
- Controller 同时负责 HTTP 和业务路由
- 后面配置化 `fail`、timeout、真实 API key 会很乱
- 测试时不容易替换依赖
- 不符合 Spring 项目的常见分层

Controller 最好只做 HTTP 相关事情：

```text
接收请求
调用 service
返回响应
```

业务流程放到 Service：

```text
ChatService 调 ProviderRouter
```

对象创建交给 Spring：

```text
ProviderConfig 创建 provider/router bean
```

## 2. Spring Bean 是什么

你可以先把 Spring Bean 理解成：

```text
由 Spring 创建、保存、管理的对象。
```

普通 Java：

```java
ProviderRouter router = new ProviderRouter(...);
```

Spring 风格：

```text
Spring 创建 ProviderRouter
需要的地方通过构造方法拿到它
```

这样对象关系由 Spring 维护，不散落在各个类里。

## 3. 依赖注入是什么

依赖注入，英文 Dependency Injection，简称 DI。

例子：

```java
public class ChatService {

    private final ProviderRouter router;

    public ChatService(ProviderRouter router) {
        this.router = router;
    }
}
```

`ChatService` 需要 `ProviderRouter`，但它不自己 `new ProviderRouter(...)`。

它通过构造方法声明：

```text
我需要一个 ProviderRouter。
```

Spring 看到后，会把已经管理的 `ProviderRouter` 传进来。

这就是依赖注入。

## 4. @Service 是什么

`@Service` 是一个 Spring 注解。

它表示：

```text
这个类是业务服务类，请 Spring 创建并管理它。
```

比如：

```java
@Service
public class ChatService {
}
```

Spring 启动时会扫描到它，然后创建一个 `ChatService` 对象。

## 5. @Configuration 和 @Bean 是什么

有些类是你自己写的，但你不想在类上加 `@Service`，或者创建时需要传参数。

例如：

```java
new FastMockProvider(false)
```

这个 `false` 是构造参数。我们可以用配置类集中创建它。

```java
@Configuration
public class ProviderConfig {

    @Bean
    public LlmProvider fastProvider() {
        return new FastMockProvider(false);
    }
}
```

解释：

```java
@Configuration
```

告诉 Spring：这是配置类。

```java
@Bean
```

告诉 Spring：这个方法返回的对象，请你管理起来。

## 6. Day 6 的目标结构

今天结束后，结构应该变成：

```text
api/
  ChatController.java
  HealthController.java

service/
  ChatService.java

config/
  ProviderConfig.java

provider/
  LlmProvider.java
  FastMockProvider.java
  SafeMockProvider.java
  ProviderRouter.java
```

调用链：

```text
ChatController
  -> ChatService
  -> ProviderRouter
  -> Provider
```

## 7. 新增 ChatService

创建文件：

```text
src/main/java/com/example/llmgateway/service/ChatService.java
```

内容：

```java
package com.example.llmgateway.service;

import com.example.llmgateway.domain.ChatRequest;
import com.example.llmgateway.domain.ChatResponse;
import com.example.llmgateway.provider.ProviderRouter;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private final ProviderRouter router;
    private final ProviderRouter fallbackDemoRouter;

    public ChatService(ProviderRouter router, ProviderRouter fallbackDemoRouter) {
        this.router = router;
        this.fallbackDemoRouter = fallbackDemoRouter;
    }

    public ChatResponse chat(ChatRequest request) {
        return router.route(request);
    }

    public ChatResponse fallbackDemo(ChatRequest request) {
        return fallbackDemoRouter.route(request);
    }
}
```

这里暂时有两个 router：

- 正常 router
- fallback demo router

这是为了保持 Day 5 的两个 endpoint 行为不变。

## 8. 新增 ProviderConfig

创建文件：

```text
src/main/java/com/example/llmgateway/config/ProviderConfig.java
```

内容：

```java
package com.example.llmgateway.config;

import com.example.llmgateway.provider.FastMockProvider;
import com.example.llmgateway.provider.ProviderRouter;
import com.example.llmgateway.provider.SafeMockProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class ProviderConfig {

    @Bean
    public FastMockProvider fastMockProvider() {
        return new FastMockProvider(false);
    }

    @Bean
    public SafeMockProvider safeMockProvider() {
        return new SafeMockProvider();
    }

    @Bean
    @Primary
    public ProviderRouter providerRouter(
            FastMockProvider fastMockProvider,
            SafeMockProvider safeMockProvider
    ) {
        return new ProviderRouter(fastMockProvider, safeMockProvider);
    }

    @Bean
    public ProviderRouter fallbackDemoRouter(SafeMockProvider safeMockProvider) {
        return new ProviderRouter(
                new FastMockProvider(true),
                safeMockProvider
        );
    }
}
```

这里出现了 `@Primary`。

原因是我们有两个 `ProviderRouter`：

```text
providerRouter
fallbackDemoRouter
```

如果某个地方只说“我要一个 ProviderRouter”，Spring 会不知道给哪个。

`@Primary` 的意思是：

```text
默认优先用这个。
```

但在 `ChatService` 里，我们有两个参数：

```java
ProviderRouter router
ProviderRouter fallbackDemoRouter
```

Spring 会优先按参数名匹配 bean 名。这里参数名要和 bean 方法名对应。

如果后面你遇到注入歧义，我们再引入更明确的 `@Qualifier`。

## 9. 重构 ChatController

把 `ChatController` 改成：

```java
package com.example.llmgateway.api;

import com.example.llmgateway.domain.ChatRequest;
import com.example.llmgateway.domain.ChatResponse;
import com.example.llmgateway.service.ChatService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/api/chat")
    public ChatResponse chat(@RequestBody ChatRequest chatRequest) {
        return chatService.chat(chatRequest);
    }

    @PostMapping("/api/chat/fallback-demo")
    public ChatResponse fallbackDemo(@RequestBody ChatRequest chatRequest) {
        return chatService.fallbackDemo(chatRequest);
    }
}
```

现在 Controller 不再知道：

- `FastMockProvider`
- `SafeMockProvider`
- `ProviderRouter` 怎么创建

它只知道：

```text
收到 HTTP 请求后调用 ChatService。
```

这就是分层。

## 10. 测试会发生什么变化

你现在的 `ChatControllerTests` 是普通 JUnit 测试，直接：

```java
ChatController controller = new ChatController();
```

Day 6 后不行了，因为构造方法需要：

```java
new ChatController(chatService)
```

为了不超纲，今天可以改成测试 `ChatService`，或者手动组装 Controller：

```java
ProviderRouter router = new ProviderRouter(
        new FastMockProvider(false),
        new SafeMockProvider()
);
ProviderRouter fallbackDemoRouter = new ProviderRouter(
        new FastMockProvider(true),
        new SafeMockProvider()
);
ChatService service = new ChatService(router, fallbackDemoRouter);
ChatController controller = new ChatController(service);
```

这虽然手动，但测试简单清晰。

MockMvc 仍然放到后面。

## 11. Day 6 操作清单

按顺序做：

1. 创建 `service` 包
2. 创建 `ChatService`
3. 创建 `config` 包
4. 创建 `ProviderConfig`
5. 重构 `ChatController`
6. 修正 `ChatControllerTests`
7. 跑测试：

```powershell
Set-Location C:\dev\llm-gateway
$env:JAVA_HOME = "D:\Android_Studio\jbr"
.\mvnw.cmd test
```

8. 启动服务：

```powershell
.\mvnw.cmd spring-boot:run
```

9. curl 重新验证 Day 5 的三个接口
10. 写 `docs/notes/day06.md`
11. 更新学习日志

## 12. 自测问题

完成后回答：

1. Spring Bean 是什么？
2. 依赖注入是什么？
3. `@Service` 做了什么？
4. `@Configuration` 做了什么？
5. `@Bean` 做了什么？
6. 为什么 Controller 不应该直接创建 ProviderRouter？
7. `ChatService` 的职责是什么？
8. `ProviderConfig` 的职责是什么？
9. 为什么多个同类型 Bean 可能导致歧义？
10. Day 6 重构后，curl 行为为什么应该不变？

## 13. Day 6 完成标准

满足这些就算通过：

- [ ] `ChatService` 存在
- [ ] `ProviderConfig` 存在
- [ ] `ChatController` 通过构造方法注入 `ChatService`
- [ ] Controller 不再直接 `new FastMockProvider`
- [ ] `.\mvnw.cmd test` 通过
- [ ] curl 行为和 Day 5 一致
- [ ] 写了 `docs/notes/day06.md`
- [ ] 更新学习日志

Day 6 不是功能变多，而是项目结构从 demo 走向后端工程。

