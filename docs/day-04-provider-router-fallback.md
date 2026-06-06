# Day 4: Provider 接口、两个 mock provider、路由和失败自动切换

Day 4 开始进入 MVP 的核心。

前 3 天你完成了：

- Day 1：知道项目怎么跑
- Day 2：会写普通 Java 类和测试
- Day 3：会用 `record`、`enum`、`List` 建模

今天要把这些拼起来，做出 LLM Gateway 的核心业务骨架：

```text
ChatRequest
  -> ProviderRouter
  -> LlmProvider
  -> ChatResponse
```

今天仍然不写 HTTP Controller，不用 curl。先把 Java 层的 provider 路由和失败切换写扎实。只要这一层正确，明天接 API 入口会很顺。

## 0. 今天的目标

今天要完成：

- [ ] 定义 `LlmProvider` 接口
- [ ] 实现 `FastMockProvider`
- [ ] 实现 `SafeMockProvider`
- [ ] 实现 `ProviderRouter`
- [ ] 支持按 `model` 选择 provider
- [ ] 支持主 provider 失败时 fallback 到备用 provider
- [ ] 写测试覆盖正常路由和 fallback
- [ ] `.\mvnw.cmd test` 通过
- [ ] 写 `docs/notes/day04.md`
- [ ] 更新学习日志

## 1. 为什么要有 provider 接口

你的 MVP 目标是：

```text
一个 API 入口
支持至少两个模型的路由
健康检查
失败自动切换
curl 能调通
```

现在先关注这部分：

```text
支持至少两个模型的路由
失败自动切换
```

以后不同 provider 可能是：

- OpenAI
- DeepSeek
- 通义
- Ollama
- mock-fast
- mock-safe

它们的调用细节不同，但对 gateway 来说，都应该像这样使用：

```java
ChatResponse response = provider.chat(request);
```

这就是接口的价值：

```text
对外暴露统一能力，隐藏具体实现差异。
```

## 2. interface 是什么

Java 的 `interface` 可以理解成“能力契约”。

例如：

```java
public interface LlmProvider {
    ProviderType providerType();

    ChatResponse chat(ChatRequest request);
}
```

这表示：

```text
只要一个类说自己是 LlmProvider，它就必须提供 providerType() 和 chat(...) 这两个方法。
```

接口本身不关心具体怎么做。

具体实现交给 class：

```java
public class FastMockProvider implements LlmProvider {
    ...
}
```

`implements` 的意思是：

```text
这个类实现了这个接口要求的能力。
```

## 3. Day 4 的包结构

今天建议新增：

```text
src/main/java/com/example/llmgateway/provider/
  LlmProvider.java
  FastMockProvider.java
  SafeMockProvider.java
  ProviderRouter.java

src/test/java/com/example/llmgateway/provider/
  ProviderRouterTests.java
```

`domain` 包放数据结构。

`provider` 包放 provider 调用和 provider 路由。

## 4. 定义 LlmProvider

创建文件：

```text
src/main/java/com/example/llmgateway/provider/LlmProvider.java
```

内容：

```java
package com.example.llmgateway.provider;

import com.example.llmgateway.domain.ChatRequest;
import com.example.llmgateway.domain.ChatResponse;
import com.example.llmgateway.domain.ProviderType;

public interface LlmProvider {

    ProviderType providerType();

    ChatResponse chat(ChatRequest request);
}
```

解释：

```java
ProviderType providerType();
```

返回当前 provider 是 `FAST` 还是 `SAFE`。

```java
ChatResponse chat(ChatRequest request);
```

接收 `ChatRequest`，返回 `ChatResponse`。

这就是 gateway 调 provider 的最小统一入口。

## 5. 实现 FastMockProvider

创建文件：

```text
src/main/java/com/example/llmgateway/provider/FastMockProvider.java
```

内容：

```java
package com.example.llmgateway.provider;

import com.example.llmgateway.domain.ChatRequest;
import com.example.llmgateway.domain.ChatResponse;
import com.example.llmgateway.domain.ProviderType;

public class FastMockProvider implements LlmProvider {

    private final boolean fail;

    public FastMockProvider(boolean fail) {
        this.fail = fail;
    }

    @Override
    public ProviderType providerType() {
        return ProviderType.FAST;
    }

    @Override
    public ChatResponse chat(ChatRequest request) {
        if (fail) {
            throw new IllegalStateException("fast provider failed");
        }

        return new ChatResponse(
                request.model(),
                ProviderType.FAST,
                "mock response from fast provider"
        );
    }
}
```

这里故意加了：

```java
private final boolean fail;
```

这是为了测试 fallback。

当：

```java
new FastMockProvider(false)
```

它正常返回。

当：

```java
new FastMockProvider(true)
```

它会抛异常，模拟 provider 调用失败。

今天先用 `IllegalStateException`，后面可以换成项目自己的异常类型。

## 6. 实现 SafeMockProvider

创建文件：

```text
src/main/java/com/example/llmgateway/provider/SafeMockProvider.java
```

内容：

```java
package com.example.llmgateway.provider;

import com.example.llmgateway.domain.ChatRequest;
import com.example.llmgateway.domain.ChatResponse;
import com.example.llmgateway.domain.ProviderType;

public class SafeMockProvider implements LlmProvider {

    @Override
    public ProviderType providerType() {
        return ProviderType.SAFE;
    }

    @Override
    public ChatResponse chat(ChatRequest request) {
        return new ChatResponse(
                request.model(),
                ProviderType.SAFE,
                "mock response from safe provider"
        );
    }
}
```

`SAFE` provider 暂时永远成功。

在 MVP 里它就是 fallback provider。

## 7. 实现 ProviderRouter

创建文件：

```text
src/main/java/com/example/llmgateway/provider/ProviderRouter.java
```

内容：

```java
package com.example.llmgateway.provider;

import com.example.llmgateway.domain.ChatRequest;
import com.example.llmgateway.domain.ChatResponse;

public class ProviderRouter {

    private final LlmProvider fastProvider;
    private final LlmProvider safeProvider;

    public ProviderRouter(LlmProvider fastProvider, LlmProvider safeProvider) {
        this.fastProvider = fastProvider;
        this.safeProvider = safeProvider;
    }

    public ChatResponse route(ChatRequest request) {
        if ("fast".equals(request.model())) {
            return callWithFallback(fastProvider, safeProvider, request);
        }

        return safeProvider.chat(request);
    }

    private ChatResponse callWithFallback(
            LlmProvider primaryProvider,
            LlmProvider fallbackProvider,
            ChatRequest request
    ) {
        try {
            return primaryProvider.chat(request);
        } catch (RuntimeException ex) {
            return fallbackProvider.chat(request);
        }
    }
}
```

这里有几个重要点。

### 7.1 为什么写 `"fast".equals(request.model())`

你 Day 2 写的是：

```java
model.equals("fast")
```

这里我建议写：

```java
"fast".equals(request.model())
```

原因是：如果 `request.model()` 是 `null`，第一种写法会空指针异常，第二种不会。

今天不深入空指针，但先养成这个习惯。

### 7.2 什么是 fallback

核心逻辑：

```java
try {
    return primaryProvider.chat(request);
} catch (RuntimeException ex) {
    return fallbackProvider.chat(request);
}
```

意思是：

```text
先调用主 provider。
如果主 provider 抛异常，就调用备用 provider。
```

这就是 MVP 的“失败自动切换”。

### 7.3 为什么暂时捕获 RuntimeException

因为今天还没有定义项目自己的异常体系。

后面可以改成：

```java
ProviderException
```

但 Day 4 先把控制流跑通。

## 8. 写 ProviderRouterTests

创建文件：

```text
src/test/java/com/example/llmgateway/provider/ProviderRouterTests.java
```

内容：

```java
package com.example.llmgateway.provider;

import com.example.llmgateway.domain.ChatMessage;
import com.example.llmgateway.domain.ChatRequest;
import com.example.llmgateway.domain.ChatResponse;
import com.example.llmgateway.domain.ProviderType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProviderRouterTests {

    @Test
    void routesFastModelToFastProvider() {
        ProviderRouter router = new ProviderRouter(
                new FastMockProvider(false),
                new SafeMockProvider()
        );

        ChatResponse response = router.route(request("fast"));

        assertEquals(ProviderType.FAST, response.provider());
        assertEquals("mock response from fast provider", response.content());
    }

    @Test
    void routesUnknownModelToSafeProvider() {
        ProviderRouter router = new ProviderRouter(
                new FastMockProvider(false),
                new SafeMockProvider()
        );

        ChatResponse response = router.route(request("unknown"));

        assertEquals(ProviderType.SAFE, response.provider());
        assertEquals("mock response from safe provider", response.content());
    }

    @Test
    void fallsBackToSafeProviderWhenFastProviderFails() {
        ProviderRouter router = new ProviderRouter(
                new FastMockProvider(true),
                new SafeMockProvider()
        );

        ChatResponse response = router.route(request("fast"));

        assertEquals(ProviderType.SAFE, response.provider());
        assertEquals("mock response from safe provider", response.content());
    }

    private ChatRequest request(String model) {
        return new ChatRequest(
                model,
                List.of(new ChatMessage("user", "hello"))
        );
    }
}
```

这三个测试分别验证：

- `fast` model 正常走 `FAST`
- 未知 model 走 `SAFE`
- `FAST` provider 失败时自动切换到 `SAFE`

第三个测试就是今天最重要的验收点。

## 9. 今天要理解的 Java 概念

### interface

接口定义“必须有什么方法”。

```java
public interface LlmProvider {
    ChatResponse chat(ChatRequest request);
}
```

### implements

类实现接口。

```java
public class FastMockProvider implements LlmProvider {
}
```

### @Override

表示这个方法是在实现接口或重写父类方法。

```java
@Override
public ChatResponse chat(ChatRequest request) {
}
```

如果方法名写错，编译器会提醒你。

### try/catch

处理异常。

```java
try {
    return primaryProvider.chat(request);
} catch (RuntimeException ex) {
    return fallbackProvider.chat(request);
}
```

### private 方法

只在当前类内部使用。

```java
private ChatResponse callWithFallback(...)
```

这里不需要给外部调用，所以设成 `private`。

## 10. 和最终 MVP 的关系

Day 4 完成后，你已经有了 MVP 最核心的业务流程：

```text
ChatRequest
  -> ProviderRouter
  -> FastMockProvider or SafeMockProvider
  -> ChatResponse
```

明天可以做：

```text
HTTP POST /api/chat
  -> ChatRequest
  -> ProviderRouter
  -> ChatResponse JSON
```

再下一步做：

```text
GET /api/health
curl 验证
```

所以 Day 4 是从“学习代码”进入“项目核心”的转折点。

## 11. 操作清单

按顺序做：

1. 创建 `LlmProvider`
2. 创建 `FastMockProvider`
3. 创建 `SafeMockProvider`
4. 创建 `ProviderRouter`
5. 创建 `ProviderRouterTests`
6. 跑测试：

```powershell
Set-Location C:\dev\llm-gateway
$env:JAVA_HOME = "D:\Android_Studio\jbr"
.\mvnw.cmd test
```

7. 写 `docs/notes/day04.md`
8. 更新 `docs/learning-log.md`

## 12. 自测问题

完成后回答：

1. `interface` 和 `class` 的区别是什么？
2. `implements LlmProvider` 表示什么？
3. `@Override` 有什么用？
4. `FastMockProvider(true)` 为什么会失败？
5. `ProviderRouter.route(...)` 做了什么？
6. 为什么未知 model 走 safe provider？
7. fallback 是在哪个方法里实现的？
8. `try/catch` 捕获到异常后发生了什么？
9. 为什么今天还不写 Controller？
10. Day 4 和 MVP 目标有什么关系？

## 13. 完成标准

满足这些就算 Day 4 通过：

- [ ] provider 包下 4 个类/接口存在
- [ ] `ProviderRouterTests` 至少 3 个测试存在
- [ ] `.\mvnw.cmd test` 通过
- [ ] 能解释正常路由
- [ ] 能解释失败自动切换
- [ ] 写了 `docs/notes/day04.md`
- [ ] 更新了 `docs/learning-log.md`

