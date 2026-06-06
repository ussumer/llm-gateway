# Milestone 01: Java 零基础入门和项目最小闭环

这个 milestone 是从 Java 0 开始的第一阶段。

目标不是做 LLM Gateway 功能，而是让你第一次真正掌握：

- Java 文件怎么写
- Java 类怎么组织
- Maven 项目怎么测试
- Spring Boot 项目怎么启动
- 一个最简单的 HTTP 接口怎么跑通
- 如何把学习过程记录到项目里

完成后，你应该能独立解释并修改当前 Spring Boot 项目里的基础代码。

## 评估

之前的 Milestone 01 方向是对的，但对 Java 0 来说偏快。

问题在于它同时要求：

- Java 语法
- record / enum / interface
- Spring Controller
- Service 分层
- POST JSON 请求
- Mock chat API
- 测试

这些内容对有 Java 基础的人是一个小 milestone；但对 Java 0 的你来说，更合理的第一个 milestone 应该只做到：

1. 会跑项目
2. 会写最基本 Java 代码
3. 会写一个简单测试
4. 会写一个 `GET /api/ping`
5. 会记录学习日志

`POST /v1/chat/completions` 和 mock chat 逻辑放到 Milestone 02 更合适。

## 时间预期

建议用时：5-7 天。

如果每天学习 1 小时，可以用 7-10 天。

不要赶进度。这个 milestone 的核心是打地基。

## 最终交付物

完成后，项目里应该有：

- [ ] 一份学习日志，至少 3 条记录
- [ ] 一个 `GET /api/ping` 接口
- [ ] 一个 `ProviderType` enum
- [ ] 一个 `ChatMessage` record
- [ ] 一个最小的普通 Java service
- [ ] 至少 1 个 JUnit 测试
- [ ] Windows PowerShell 下测试通过

## Day 1: 认识项目和运行环境

目标：知道这个项目是怎么跑起来的。

具体指导见：

- [Day 1: 认识项目和运行环境](day-01-project-and-environment.md)

你要理解：

- `pom.xml` 是 Maven 项目的配置文件
- `src/main/java` 放正式代码
- `src/test/java` 放测试代码
- `src/main/resources/application.yaml` 放配置
- `target/` 是构建产物，不需要手动维护
- `LlmGatewayApplication.java` 是 Spring Boot 入口

必须完成：

- [ ] 用 IntelliJ IDEA 打开项目
- [ ] 找到 `LlmGatewayApplication.java`
- [ ] 找到 `pom.xml`
- [ ] 在 Windows PowerShell 跑通测试

验证命令：

```powershell
Set-Location C:\dev\llm-gateway
$env:JAVA_HOME = "D:\Android_Studio\jbr"
.\mvnw.cmd test
```

学习日志要回答：

- 我知道 `pom.xml` 是做什么的吗？
- 我知道 `main` 方法在哪里吗？
- 我知道测试命令怎么运行吗？

## Day 2: Java 最小语法

目标：能读懂最基础的 Java 代码。

具体指导见：

- [Day 2: Java 最小语法, 为模型路由做准备](day-02-java-minimum-for-routing.md)

学习内容：

- `package`
- `import`
- `class`
- `public`
- `private`
- 变量
- `String`
- `int`
- 方法
- 方法参数
- 方法返回值

你需要能解释这个结构：

```java
package com.example.llmgateway;

public class Example {

    public String hello(String name) {
        return "hello " + name;
    }
}
```

必须完成：

- [ ] 新建一个普通 Java 类，比如 `LearningExamples`
- [ ] 写一个返回字符串的方法
- [ ] 写一个返回数字的方法
- [ ] 写一个 JUnit 测试验证它

建议位置：

```text
src/main/java/com/example/llmgateway/learning/LearningExamples.java
src/test/java/com/example/llmgateway/learning/LearningExamplesTests.java
```

学习日志要回答：

- `class` 是什么？
- 方法参数是什么？
- `return` 是什么？
- 测试为什么能证明方法是对的？

## Day 3: record 和 enum

目标：开始为 LLM Gateway 准备最小领域模型。

具体指导见：

- [Day 3: record、enum、List 和 LLM Gateway 的领域模型](day-03-domain-record-enum.md)

学习内容：

- `enum` 表示固定选项
- `record` 表示简单数据结构
- 字段和构造参数
- Java 文件名和类型名的关系

必须完成：

- [ ] 新建 `ProviderType`
- [ ] 新建 `ChatMessage`
- [ ] 给它们写最小测试

建议代码：

```java
package com.example.llmgateway.domain;

public enum ProviderType {
    MOCK
}
```

```java
package com.example.llmgateway.domain;

public record ChatMessage(String role, String content) {
}
```

测试要证明：

- [ ] `ProviderType.MOCK` 存在
- [ ] `new ChatMessage("user", "hello")` 能取出 `role`
- [ ] `new ChatMessage("user", "hello")` 能取出 `content`

学习日志要回答：

- `enum` 适合表达什么？
- `record` 和普通 class 的区别是什么？
- 为什么 `ChatMessage` 不应该随便用 `Map<String, String>` 表示？

## Day 4: List 和最小 Service

目标：理解“多个消息”和“业务逻辑对象”。

当前项目节奏已提速。Day 4 直接进入 provider 路由和 fallback：

- [Day 4: Provider 接口、两个 mock provider、路由和失败自动切换](day-04-provider-router-fallback.md)

学习内容：

- `List`
- `List.of(...)`
- 普通 Java class
- 构造返回对象
- service 是放业务逻辑的地方

必须完成：

- [ ] 新建 `MockChatService`
- [ ] 方法接收 `List<ChatMessage>`
- [ ] 返回一个 mock 字符串
- [ ] 写测试验证返回值

建议代码方向：

```java
package com.example.llmgateway.service;

import com.example.llmgateway.domain.ChatMessage;
import java.util.List;

public class MockChatService {

    public String reply(List<ChatMessage> messages) {
        return "mock response";
    }
}
```

测试要证明：

- [ ] 传入一个 user message
- [ ] service 返回 `mock response`

学习日志要回答：

- `List<ChatMessage>` 是什么？
- 为什么 service 不直接写在 Controller 里？
- 现在这个 service 为什么还不是 Spring Bean？

## Day 5: Spring Boot 最小 GET 接口

目标：第一次写出能被浏览器或 curl 访问的接口。

当前项目节奏已提速。Day 5 直接接入 HTTP API 和 curl：

- [Day 5: Spring HTTP API、健康检查和 curl 调通](day-05-spring-api-curl.md)

学习内容：

- `@RestController`
- `@GetMapping`
- Spring Boot 自动扫描
- Controller 方法返回值如何变成 JSON

必须完成：

- [ ] 新建 `PingController`
- [ ] 实现 `GET /api/ping`
- [ ] 返回 `{ "message": "pong" }`
- [ ] 启动项目并手动访问接口

建议代码方向：

```java
package com.example.llmgateway.api;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PingController {

    @GetMapping("/api/ping")
    public Map<String, String> ping() {
        return Map.of("message", "pong");
    }
}
```

启动命令：

```powershell
Set-Location C:\dev\llm-gateway
$env:JAVA_HOME = "D:\Android_Studio\jbr"
.\mvnw.cmd spring-boot:run
```

访问：

```text
http://localhost:8080/api/ping
```

学习日志要回答：

- `@RestController` 做了什么？
- `@GetMapping("/api/ping")` 做了什么？
- 为什么返回 `Map` 会变成 JSON？

## Day 6: 给接口写测试

目标：不是只会手动点接口，而是能用测试证明接口存在。

学习内容：

- `@SpringBootTest`
- Spring Boot 测试启动上下文
- 测试通过和失败意味着什么

必须完成：

- [ ] 保留现有 `contextLoads` 测试
- [ ] 新增一个针对 `PingController` 的测试，或者先写一个普通 service 测试
- [ ] 确保 `.\mvnw.cmd test` 通过

最低要求：

- 如果 Spring 接口测试暂时难，可以先保证 `MockChatService` 的普通 JUnit 测试通过。
- 但 milestone 结束前，必须至少知道 `@SpringBootTest` 是用来启动 Spring 上下文的。

学习日志要回答：

- 普通单元测试和 Spring Boot 测试有什么区别？
- 为什么每次改代码后要跑测试？
- 测试失败时应该先看哪里？

## Day 7: 复盘和整理

目标：把学到的东西固定下来。

必须完成：

- [ ] `docs/learning-log.md` 至少 3 条记录
- [ ] 所有新增代码能编译
- [ ] Windows 下 `.\mvnw.cmd test` 通过
- [ ] 自己写一段 100-200 字复盘

复盘问题：

- 我现在能不能解释 Java 的 `class`？
- 我现在能不能解释 `record`？
- 我现在能不能解释 `enum`？
- 我现在能不能解释 Controller？
- 我现在能不能从命令行跑测试？
- 我现在最不理解的点是什么？

## 验收标准

Milestone 01 通过条件：

- [ ] 能用 IntelliJ IDEA 打开项目
- [ ] 能在 Windows PowerShell 跑 `.\mvnw.cmd test`
- [ ] 能解释 `pom.xml` 的作用
- [ ] 能解释 `src/main/java` 和 `src/test/java` 的区别
- [ ] 能写一个普通 Java 类
- [ ] 能写一个 `record`
- [ ] 能写一个 `enum`
- [ ] 能写一个接收 `List<ChatMessage>` 的方法
- [ ] 能写一个最小 JUnit 测试
- [ ] 能实现 `GET /api/ping`
- [ ] 能启动项目并访问 `/api/ping`
- [ ] 学习日志至少 3 条

## 本阶段不要做

暂时不要做：

- 不接真实 LLM API
- 不写 `POST /v1/chat/completions`
- 不做 OpenAI-compatible 协议
- 不加数据库
- 不做鉴权
- 不做限流
- 不做 streaming
- 不研究 Spring AI

这些会放到后面的 milestone。第一阶段只解决一个问题：你能不能从 Java 0 走到一个能运行、能测试、能解释的 Spring Boot 最小项目。
