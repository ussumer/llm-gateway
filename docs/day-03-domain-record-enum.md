# Day 3: record、enum、List 和 LLM Gateway 的领域模型

Day 3 开始从纯练习代码进入真实项目代码。

Day 2 你写了 `LearningExamples`，里面有一个非常粗糙的 `chooseProvider(String model)`。它已经有了 MVP 的核心影子：

```text
输入 model -> 选择 provider
```

Day 3 要做的是把这个想法从练习包 `learning` 推进到真实项目的 `domain` 包里。今天仍然不写 HTTP Controller，不接真实 LLM API，但要开始定义 LLM Gateway 处理请求时需要的数据结构。

## 0. 今天要学什么

今天的核心内容：

- `enum`：表示固定选项，比如 provider 类型
- `record`：表示不可变数据，比如聊天消息、请求、响应
- `List<T>`：表示多个同类型对象，比如多条 message
- `null` 风险：为什么后面要小心空值
- domain 包：为什么要把项目核心概念放在一个清晰的位置
- 测试 domain 模型：证明数据结构和基础方法符合预期

今天的产出：

- [ ] `ProviderType` enum
- [ ] `ChatMessage` record
- [ ] `ChatRequest` record
- [ ] `ChatResponse` record
- [ ] domain 模型测试
- [ ] Day 3 学习笔记
- [ ] Day 3 学习日志
- [ ] `.\mvnw.cmd test` 通过

## 1. 为什么要有 domain 包

项目以后会有很多层：

```text
api        接收 HTTP 请求
service    组织业务流程
provider   调用不同模型提供方
domain     描述业务对象
```

`domain` 可以理解成“这个项目真正关心的业务概念”。

对 LLM Gateway 来说，最基础的 domain 概念包括：

- provider 类型
- chat message
- chat request
- chat response
- route result

今天先做前四个。

建议目录：

```text
src/main/java/com/example/llmgateway/domain/
```

测试目录：

```text
src/test/java/com/example/llmgateway/domain/
```

## 2. enum 是什么

`enum` 用来表达一组固定选项。

比如你的 MVP 里至少要有两个 mock/model provider：

```text
FAST
SAFE
```

用字符串也能写：

```java
String provider = "FAST";
```

但字符串有问题：

```java
String provider = "FATS"; // 拼错了，编译器也不知道
```

`enum` 能把选项限制住：

```java
ProviderType provider = ProviderType.FAST;
```

如果你写：

```java
ProviderType provider = ProviderType.FATS;
```

编译器会直接报错。

这就是 enum 的价值：

```text
把“随便写字符串”变成“只能从固定选项里选”。
```

## 3. 创建 ProviderType

创建文件：

```text
src/main/java/com/example/llmgateway/domain/ProviderType.java
```

内容：

```java
package com.example.llmgateway.domain;

public enum ProviderType {
    FAST("mock-fast-provider"),
    SAFE("mock-safe-provider");

    private final String providerName;

    ProviderType(String providerName) {
        this.providerName = providerName;
    }

    public String providerName() {
        return providerName;
    }
}
```

这比最简单的 enum 多一点内容。逐段看。

```java
public enum ProviderType {
```

定义一个 enum，名字叫 `ProviderType`。

```java
FAST("mock-fast-provider"),
SAFE("mock-safe-provider");
```

定义两个选项。每个选项都有一个字符串参数。

```java
private final String providerName;
```

这是字段。`private` 表示外部不能直接访问。`final` 表示赋值后不再改变。

```java
ProviderType(String providerName) {
    this.providerName = providerName;
}
```

这是 enum 的构造方法。它把 `FAST("mock-fast-provider")` 里的字符串保存到字段里。

```java
public String providerName() {
    return providerName;
}
```

这是公开方法，让外部能读取 provider 名。

今天你不需要完全掌握构造方法，但要知道：

```text
enum 不只能放名字，也能带字段和方法。
```

这对后面 provider 路由很有用。

## 4. record 是什么

`record` 是 Java 里适合表达简单数据对象的语法。

例如一条聊天消息：

```java
public record ChatMessage(String role, String content) {
}
```

这句话会自动生成：

- 构造方法
- `role()` 方法
- `content()` 方法
- `equals`
- `hashCode`
- `toString`

所以你可以这样用：

```java
ChatMessage message = new ChatMessage("user", "hello");

String role = message.role();
String content = message.content();
```

注意：record 访问字段不是 `message.role`，而是：

```java
message.role()
```

## 5. 为什么 record 适合请求和响应

LLM Gateway 会处理很多结构化数据：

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

你可以用 `Map` 表示它，但会很乱：

```java
Map<String, Object> request
```

问题是：

- key 容易拼错
- value 类型不清楚
- IDE 提示少
- 测试难读
- 后面维护痛苦

用 record 更清楚：

```java
public record ChatRequest(String model, List<ChatMessage> messages) {
}
```

这句话直接表达：

```text
ChatRequest 有一个 model，还有一组 messages。
```

这就是项目可读性。

## 6. 创建 ChatMessage

创建文件：

```text
src/main/java/com/example/llmgateway/domain/ChatMessage.java
```

内容：

```java
package com.example.llmgateway.domain;

public record ChatMessage(String role, String content) {
}
```

暂时允许 role 是任意字符串，比如：

```text
user
assistant
system
```

后面如果需要，我们可以再把 role 也改成 enum。

## 7. 创建 ChatRequest

创建文件：

```text
src/main/java/com/example/llmgateway/domain/ChatRequest.java
```

内容：

```java
package com.example.llmgateway.domain;

import java.util.List;

public record ChatRequest(String model, List<ChatMessage> messages) {
}
```

这里第一次用到 `List<ChatMessage>`。

它表示：

```text
一个 ChatRequest 里有多条 ChatMessage。
```

`List<T>` 是 Java 泛型。你现在可以先理解成：

```text
List<ChatMessage> = 一个只放 ChatMessage 的列表
List<String> = 一个只放 String 的列表
```

## 8. 创建 ChatResponse

创建文件：

```text
src/main/java/com/example/llmgateway/domain/ChatResponse.java
```

内容：

```java
package com.example.llmgateway.domain;

public record ChatResponse(String model, ProviderType provider, String content) {
}
```

这个 response 暂时不是完整 OpenAI 协议。

它只是 MVP 的最小响应：

```text
model     这次请求使用的模型名
provider  这次实际走的 provider
content   模型返回内容
```

后面 curl 可能会看到类似：

```json
{
  "model": "fast",
  "provider": "FAST",
  "content": "mock response from fast provider"
}
```

注意：这里 `provider` 用的是 `ProviderType`，不是随便一个字符串。

## 9. List.of 是什么

测试里你会写：

```java
List<ChatMessage> messages = List.of(
    new ChatMessage("user", "hello")
);
```

`List.of(...)` 可以快速创建一个列表。

如果有多条：

```java
List<ChatMessage> messages = List.of(
    new ChatMessage("system", "You are helpful."),
    new ChatMessage("user", "hello")
);
```

记住：

```text
List.of 创建的是一个不可变列表。
```

今天不用深入不可变，只要知道它适合测试和简单初始化。

## 10. 创建 domain 测试

创建文件：

```text
src/test/java/com/example/llmgateway/domain/DomainModelTests.java
```

内容：

```java
package com.example.llmgateway.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DomainModelTests {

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
        ChatRequest request = new ChatRequest("fast", List.of(message));

        assertEquals("fast", request.model());
        assertEquals(1, request.messages().size());
        assertEquals("hello", request.messages().getFirst().content());
    }

    @Test
    void chatResponseStoresModelProviderAndContent() {
        ChatResponse response = new ChatResponse(
                "fast",
                ProviderType.FAST,
                "mock response"
        );

        assertEquals("fast", response.model());
        assertEquals(ProviderType.FAST, response.provider());
        assertEquals("mock response", response.content());
    }
}
```

这里有一个 Java 21 写法：

```java
request.messages().getFirst()
```

Java 21 的 `List` 支持 `getFirst()`。如果你想用更传统的写法，也可以写：

```java
request.messages().get(0)
```

两者在这个测试里都可以。项目目标是 Java 21，所以 `getFirst()` 能用。

## 11. 今天要理解的关键点

### enum 是固定选项

```java
ProviderType.FAST
ProviderType.SAFE
```

这比 `"fast-provider"` 这种字符串更安全。

### record 是数据载体

```java
public record ChatMessage(String role, String content) {
}
```

record 不适合放复杂业务逻辑。它适合表达“这个对象有哪些数据”。

### List 是多个对象

```java
List<ChatMessage>
```

表示一组聊天消息。

### 测试是文档

比如这个测试：

```java
void chatRequestStoresModelAndMessages()
```

它不仅验证代码，也在告诉未来读代码的人：

```text
ChatRequest 应该包含 model 和 messages。
```

## 12. 和 MVP 的关系

当前 MVP 的请求流会是：

```text
curl
  -> API entrypoint
  -> ChatRequest
  -> ProviderRouter
  -> ProviderType
  -> ChatResponse
```

今天做的是中间的数据结构。

没有这些 domain 对象，后面 Controller 只能用 `Map` 或散乱字符串接请求，项目会很快变乱。

有了这些 domain 对象，后面代码可以写成：

```java
public ChatResponse chat(ChatRequest request) {
    ...
}
```

这比：

```java
public Map<String, Object> chat(Map<String, Object> request) {
    ...
}
```

更适合作为简历项目。

## 13. 关于 null 的提前提醒

今天的 record 没做校验：

```java
new ChatMessage(null, null)
```

理论上也能创建。

这不是好事，但今天先不处理。后面做 API 入参校验时会处理：

- model 不能为空
- messages 不能为空
- message role 不能为空
- message content 不能为空

今天的目标是先理解数据结构。

## 14. Day 3 操作清单

按顺序做：

1. 创建 `src/main/java/com/example/llmgateway/domain/ProviderType.java`
2. 创建 `src/main/java/com/example/llmgateway/domain/ChatMessage.java`
3. 创建 `src/main/java/com/example/llmgateway/domain/ChatRequest.java`
4. 创建 `src/main/java/com/example/llmgateway/domain/ChatResponse.java`
5. 创建 `src/test/java/com/example/llmgateway/domain/DomainModelTests.java`
6. 运行 Windows PowerShell 测试：

```powershell
Set-Location C:\dev\llm-gateway
$env:JAVA_HOME = "D:\Android_Studio\jbr"
.\mvnw.cmd test
```

7. 写 `docs/notes/day03.md`
8. 更新 `docs/learning-log.md`

## 15. 自测问题

完成后，不看文档回答：

1. `enum` 适合表达什么？
2. 为什么 provider 类型不直接用字符串？
3. `record` 自动生成了哪些东西？
4. `ChatMessage` 里为什么是 `role` 和 `content`？
5. `ChatRequest` 为什么需要 `List<ChatMessage>`？
6. `ChatResponse` 为什么保存 `ProviderType`？
7. `List.of(...)` 做了什么？
8. `request.messages().getFirst()` 返回什么？
9. domain 包和 learning 包有什么区别？
10. 今天写的代码会如何服务后面的 API 入口？

## 16. Day 3 完成标准

满足这些就算过：

- [ ] 4 个 domain 文件存在
- [ ] `DomainModelTests` 存在
- [ ] Windows PowerShell 下 `.\mvnw.cmd test` 通过
- [ ] 你能解释 `record`、`enum`、`List<ChatMessage>`
- [ ] 你能解释为什么这些类放在 `domain` 包
- [ ] 写了 `docs/notes/day03.md`
- [ ] 更新了 `docs/learning-log.md`

## 17. 今天可以比 Day 2 多吸收一点

Day 2 是“能写方法和测试”。

Day 3 是“能建模”。

后端项目的质量，很大一部分来自建模。如果数据结构混乱，后面的 Controller、Service、Router 都会变乱。今天不用写很多业务逻辑，但要认真理解为什么 `ProviderType`、`ChatRequest`、`ChatResponse` 这些名字存在。

