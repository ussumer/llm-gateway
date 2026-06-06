# Learning Log

把每天的学习记录写在这里。记录要具体，不需要写长文。

## 记录模板

```text
日期：
学习时长：
今天学了什么：
今天改了哪些文件：
我能解释清楚的点：
还不理解的点：
下一步：
```

## Logs

### 2026-06-02: Day 1

学习时长：约 1 小时

今天学了什么：认识了 Java Maven 项目的基本结构，理解了 `pom.xml`、`mvnw.cmd`、`src/main/java`、`src/test/java`、`package`、`import`、`class`、`main` 方法、JDK/JRE、`JAVA_HOME`、Spring Boot 入口类和最小测试文件的作用。

今天改了哪些文件：写了 `docs/notes/day01.md`，记录了 Day 1 的理解和类比。

我能解释清楚的点：`pom.xml` 类似项目配置和依赖清单；`mvnw.cmd` 是项目自带的 Maven 启动脚本；`@SpringBootApplication` 是 Spring Boot 读取的注解；`contextLoads` 空测试能验证 Spring 应用上下文是否能启动。

还不理解的点：Spring Boot 如何扫描注解、如何创建对象、Controller 和 Service 后面如何协作。

下一步：进入 Day 2，学习 Java 最小语法，写普通 Java 类和 JUnit 测试，为 MVP 中的模型路由和失败切换打基础。

### 2026-06-02: Day 2

学习时长：约 1-2 小时

今天学了什么：学习并实践了普通 Java 类、对象创建、方法参数、返回值、`if` 判断、字符串 `.equals` 比较和 JUnit `assertEquals`。通过 `LearningExamples` 写了 `hello`、`add`、`chooseProvider` 三类练习方法，并理解了测试失败输出里的 `expected` 和 `was`。

今天改了哪些文件：新增 `src/main/java/com/example/llmgateway/learning/LearningExamples.java`、`src/test/java/com/example/llmgateway/learning/LearningExamplesTests.java`，写了 `docs/notes/day02.md`。

我能解释清楚的点：`new LearningExamples()` 会创建对象；方法可以接收参数并返回结果；字符串内容比较应该用 `.equals`；`chooseProvider` 已经是最小模型路由思想；JUnit 测试可以用明确的输入和期望输出证明方法行为。

还不理解的点：对象和引用的更细区别、为什么测试类不需要 `public`、后面普通 Java 类如何变成 Spring 管理的 Service。

下一步：进入 Day 3，学习 `record`、`enum`、`List` 和真实 domain 模型，把练习代码推进到 LLM Gateway MVP 会使用的数据结构。

### 2026-06-02: Day 3

学习时长：约 1 小时

今天学了什么：学习并实践了 `enum`、`record`、`List.of(...)` 和 `domain` 包。用 `ProviderType` 表达固定 provider 选项，用 `ChatMessage`、`ChatRequest`、`ChatResponse` 表达 LLM Gateway MVP 的核心数据结构。

今天改了哪些文件：新增 `src/main/java/com/example/llmgateway/domain/ProviderType.java`、`ChatMessage.java`、`ChatRequest.java`、`ChatResponse.java`，新增 `src/test/java/com/example/llmgateway/domain/DomainModelTests.java`，写了 `docs/notes/day03.md`。

我能解释清楚的点：`enum` 能限制 provider 只能从固定选项中选择；`record` 会自动生成构造方法、访问方法、`equals`、`hashCode` 和 `toString`；`List<ChatMessage>` 表示一组聊天消息；domain 包用于放项目核心业务概念。

还不理解的点：record 和普通 class 的深层取舍、什么时候需要给 record 加校验、后面 provider/router/service/controller 的边界如何划分。

下一步：进入 Day 4，开始实现 MVP 的核心路由能力：定义 provider 接口、两个 mock provider、provider router，以及主 provider 失败后的 fallback。

### 2026-06-03: Day 4

学习时长：约 1 小时

今天学了什么：学习并实践了 `interface`、`implements`、`@Override`、`try/catch` 和最小 fallback 控制流。实现了 `LlmProvider` 接口、`FastMockProvider`、`SafeMockProvider` 和 `ProviderRouter`，让 `fast` model 正常走 FAST provider，未知 model 走 SAFE provider，FAST provider 失败时自动 fallback 到 SAFE provider。

今天改了哪些文件：新增 `src/main/java/com/example/llmgateway/provider/LlmProvider.java`、`FastMockProvider.java`、`SafeMockProvider.java`、`ProviderRouter.java`，新增 `src/test/java/com/example/llmgateway/provider/ProviderRouterTests.java`，写了 `docs/notes/day04.md`。

我能解释清楚的点：接口定义统一能力；provider 实现接口；router 根据 `model` 选择 provider；`try/catch` 可以在主 provider 抛异常时切到备用 provider；`"fast".equals(request.model())` 可以避免 `request.model()` 为 `null` 时直接空指针。

还不理解的点：这些普通 Java 对象后面怎么交给 Spring 管理，Controller 如何接收 JSON 并转成 `ChatRequest`，以及 fallback 错误是否应该被记录下来。

下一步：进入 Day 5，把 provider router 接到 Spring Boot HTTP API，完成 `POST /api/chat`、`GET /api/health`，并用 `curl` 调通 MVP 的第一条端到端链路。

### 2026-06-03: Day 5

学习时长：约 1 小时

今天学了什么：学习并实践了 Spring Web 的最小 HTTP 入口：`@RestController`、`@GetMapping`、`@PostMapping` 和 `@RequestBody`。实现了 `GET /api/health`、`POST /api/chat` 和 `POST /api/chat/fallback-demo`，并用 `curl.exe` 调通 fast 路由、unknown 路由和 fallback demo。

今天改了哪些文件：新增 `src/main/java/com/example/llmgateway/api/ChatController.java`、`HealthController.java`，新增并修正 `src/test/java/com/example/llmgateway/api/ChatControllerTests.java`，写了 `docs/notes/day05.md`。

我能解释清楚的点：Controller 是 HTTP 请求进入 Java 代码的入口；`@RequestBody` 会让 Spring/Jackson 把 JSON 请求体转换成 `ChatRequest`；Controller 返回 `ChatResponse` 后会自动序列化成 JSON；PowerShell 调 `curl.exe` 时 JSON 引号要特别注意。

还不理解的点：Controller 里直接 `new ProviderRouter(...)` 不是最终设计，后面需要理解 Spring Bean、依赖注入和 Service 分层。

下一步：进入 Day 6，把 Controller 中手动创建对象的代码重构成 Spring 管理的 Bean，并引入 `ChatService` 作为业务层，让结构更接近真实后端项目。

### 2026-06-05: Day 6

学习时长：约 1-2 小时

今天学了什么：学习并实践了 Spring Bean、依赖注入、`@Service`、`@Configuration`、`@Bean`、`@Primary` 和 `@Qualifier`。把 Day 5 里 Controller 手动创建 provider/router 的代码，重构成 `ChatController -> ChatService -> ProviderRouter -> Provider` 的分层结构。

今天改了哪些文件：新增 `src/main/java/com/example/llmgateway/service/ChatService.java`、`src/main/java/com/example/llmgateway/config/ProviderConfig.java`，重构 `ChatController.java`，修正 `ChatControllerTests.java`，写了 `docs/notes/day06.md`。

我能解释清楚的点：Spring Bean 是由 Spring 创建和管理的对象；依赖注入让类通过构造方法声明依赖，而不是自己 `new`；`@Configuration` 集中描述对象装配；`@Bean` 把方法返回值交给 Spring；多个同类型 Bean 需要 `@Primary` 或 `@Qualifier` 消除歧义。

还不理解的点：Spring 启动时扫描和创建 Bean 的完整过程、Bean 名称和参数名匹配的细节、什么时候应该用 `@Bean`，什么时候应该直接在类上加 `@Service`。

下一步：进入 Day 7，补齐简历项目更需要的工程能力：统一错误响应、requestId、基础日志，以及最小配置化。

### 2026-06-06: Day 8

学习时长：约 2-3 小时

今天学了什么：学习并实践了 Spring Validation、`@Valid`、`@NotBlank`、`@NotEmpty`、统一校验错误响应、MockMvc 集成测试、OpenAI 风格 `/v1/models` 和 `/v1/chat/completions` 最小接口。理解了 `BAD_REQUEST` 和 `VALIDATION_ERROR` 的区别：前者是 JSON 解析失败，后者是 JSON 能解析但字段不合法。

今天改了哪些文件：添加了 validation 依赖；修改 `ChatRequest`、`ChatMessage`、`ChatController` 和 `GlobalExceptionHandler`；新增 `ModelController`、`ModelInfo`、`ModelListResponse`、`ChatCompletionChoice`、`ChatCompletionResponse`；新增 `ChatApiValidationTests`、`ModelControllerTest`、`ChatCompletionControllerTests`；写了 `docs/notes/day08.md`。

我能解释清楚的点：`@RequestBody` 负责把 JSON 转成 Java 对象，`@Valid` 负责校验对象；`@Valid` 放在 `List<ChatMessage>` 前可以继续校验列表里的元素；`@JsonProperty` 可以让 Java 内部字段名和外部 JSON 协议字段名不同；`ChatCompletionResponse.from(...)` 是把内部响应转换成外部 API 协议响应。

还不理解的点：Spring MVC 内部触发校验异常的完整流程、MockMvc 和真实 curl 请求之间的差异、后续真实 provider 的 HTTP 调用和错误处理细节。

下一步：进入 Day 9，学习 Provider Adapter Layer，实现 OpenAI-compatible provider 的最小骨架、配置化 base URL/API key/timeout，并用测试证明 provider 能隔离外部 API 细节。
