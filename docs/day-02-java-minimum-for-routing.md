# Day 2: Java 最小语法, 为模型路由做准备

这是一份可以直接阅读和照做的 Day 2 学习材料。

Day 1 你已经知道了一个 Java Spring Boot 项目的外壳：`pom.xml`、`src/main/java`、`src/test/java`、入口类、测试命令。Day 2 开始真正写 Java。

今天的目标不是学完 Java 语法，而是掌握后面 MVP 必须用到的一小组能力：

- 会写一个普通 Java 类
- 会写字段、方法、参数、返回值
- 会用 `if` 做最小判断
- 会用 JUnit 测试证明代码可用
- 初步理解“路由”的代码形态

这个 MVP 当前只追求：一个 API 入口、至少两个模型的路由、健康检查、失败自动切换、`curl` 能调通。今天写的练习代码会为“模型路由”和“失败切换”打底。

## 1. 今天先别碰 Spring

Spring Boot 很强，但对 Java 0 来说，直接写 Controller 很容易让你误以为 Java 就是一堆注解。

今天先写普通 Java 类。普通 Java 类不依赖 Spring，也不需要 HTTP。这样你能先看清楚业务逻辑本身。

后面我们会把这些普通类交给 Spring 管理，但那是下一步。

## 2. Java 类是什么

Java 大部分代码都写在 `class` 里。

最小形式：

```java
package com.example.llmgateway.learning;

public class LearningExamples {

    public String hello(String name) {
        return "hello " + name;
    }
}
```

逐行看：

```java
package com.example.llmgateway.learning;
```

这表示这个类属于 `com.example.llmgateway.learning` 包。对应目录应该是：

```text
src/main/java/com/example/llmgateway/learning/
```

```java
public class LearningExamples {
```

这定义了一个公开类，类名叫 `LearningExamples`。文件名必须是：

```text
LearningExamples.java
```

```java
public String hello(String name) {
```

这是一个方法。

拆开看：

```text
public      外部可以调用
String      返回值类型是字符串
hello       方法名
String name 参数类型是 String，参数名是 name
```

```java
return "hello " + name;
```

`return` 表示把结果交还给调用者。

## 3. Java 和 C/C++ 的几个关键差异

你有 C/C++ 基础，所以先建立几个差异：

### 3.1 Java 文件通常先写 package

C/C++ 里你可能写：

```cpp
#include <iostream>
```

Java 文件通常先写：

```java
package com.example.llmgateway.learning;
```

再写：

```java
import java.util.List;
```

### 3.2 Java 字符串是 `String`

Java 字符串不是 `char*`。

```java
String model = "mock-fast";
```

### 3.3 Java 对象通常用 `new` 创建

```java
LearningExamples examples = new LearningExamples();
```

这和 C++ 有点像，但 Java 没有你现在需要手动管理的 `delete`。

### 3.4 Java 方法必须写在类里面

Java 里不能像 C 那样在文件顶层直接写函数。方法要放在类里。

## 4. 为什么今天要写 `LearningExamples`

这个类不是最终业务代码，它是练习场。

你要用它学会这些动作：

- 写类
- 写方法
- 传参数
- 返回值
- 写测试
- 用 Maven 跑测试

后面写 provider 路由时，本质还是这些动作。

例如模型路由逻辑最终可能长这样：

```java
public String chooseProvider(String model) {
    if (model.equals("fast")) {
        return "provider-a";
    }
    return "provider-b";
}
```

你会发现它不神秘，就是方法、参数、返回值、判断。

## 5. 今天要创建的第一个类

创建文件：

```text
src/main/java/com/example/llmgateway/learning/LearningExamples.java
```

内容：

```java
package com.example.llmgateway.learning;

public class LearningExamples {

    public String hello(String name) {
        return "hello " + name;
    }

    public int add(int left, int right) {
        return left + right;
    }

    public String chooseProvider(String model) {
        if (model.equals("fast")) {
            return "mock-fast-provider";
        }

        return "mock-safe-provider";
    }
}
```

这里有三个方法。

### `hello`

```java
public String hello(String name)
```

输入一个名字，返回字符串。

### `add`

```java
public int add(int left, int right)
```

输入两个整数，返回它们的和。

### `chooseProvider`

```java
public String chooseProvider(String model)
```

输入一个模型名，返回 provider 名。

这个方法是今天最重要的，因为它对应 MVP 里的“至少两个模型的路由”。现在它还很粗糙，但思想已经对了：

```text
根据输入 model，选择不同 provider。
```

## 6. `if` 和 `.equals`

Java 判断字符串相等时，优先用：

```java
model.equals("fast")
```

不要先用：

```java
model == "fast"
```

原因先记住一句话：

```text
`==` 更像是在比较两个引用是不是同一个对象，`.equals` 更适合比较字符串内容是否相同。
```

以后会展开讲对象和引用。

## 7. 今天要写的测试

创建文件：

```text
src/test/java/com/example/llmgateway/learning/LearningExamplesTests.java
```

内容：

```java
package com.example.llmgateway.learning;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LearningExamplesTests {

    @Test
    void helloReturnsGreeting() {
        LearningExamples examples = new LearningExamples();

        String result = examples.hello("java");

        assertEquals("hello java", result);
    }

    @Test
    void addReturnsSum() {
        LearningExamples examples = new LearningExamples();

        int result = examples.add(2, 3);

        assertEquals(5, result);
    }

    @Test
    void chooseProviderRoutesFastModel() {
        LearningExamples examples = new LearningExamples();

        String provider = examples.chooseProvider("fast");

        assertEquals("mock-fast-provider", provider);
    }

    @Test
    void chooseProviderFallsBackToSafeProvider() {
        LearningExamples examples = new LearningExamples();

        String provider = examples.chooseProvider("unknown");

        assertEquals("mock-safe-provider", provider);
    }
}
```

这四个测试分别证明：

- 字符串方法可用
- 数字方法可用
- `fast` 模型会路由到 fast provider
- 未知模型会走默认 provider

最后一个测试已经有一点 fallback 思想：

```text
没有命中特定模型时，走一个更稳妥的默认 provider。
```

真正的失败自动切换会在后面实现。那时候不是“未知模型 fallback”，而是“provider 调用失败 fallback”。

## 8. 如何运行测试

用 Windows PowerShell：

```powershell
Set-Location C:\dev\llm-gateway
$env:JAVA_HOME = "D:\Android_Studio\jbr"
.\mvnw.cmd test
```

你要看到：

```text
BUILD SUCCESS
```

如果失败，先看失败原因。

常见错误：

```text
cannot find symbol
```

通常是类名、方法名、包名、导入写错。

```text
package ... does not exist
```

通常是 package 和目录对不上，或者 import 写错。

```text
expected: ... but was: ...
```

这是测试断言失败，说明实际返回值和你期待的不一样。

## 9. 今天要理解的测试结构

看一个测试：

```java
@Test
void addReturnsSum() {
    LearningExamples examples = new LearningExamples();

    int result = examples.add(2, 3);

    assertEquals(5, result);
}
```

它分三步：

```text
Arrange: 创建要测试的对象
Act: 调用方法
Assert: 验证结果
```

对应代码：

```java
LearningExamples examples = new LearningExamples(); // Arrange
int result = examples.add(2, 3);                    // Act
assertEquals(5, result);                            // Assert
```

以后你写后端测试，大部分也是这个结构。

## 10. 今天和 MVP 的关系

不要觉得 `LearningExamples` 很幼稚。它对应的项目能力是：

```text
输入 model -> 选择 provider -> 返回结果
```

MVP 里会变成：

```text
curl 发送请求
  -> Controller 接收 model
  -> Router 选择 provider
  -> Provider 返回 mock 响应
  -> 如果主 provider 失败，切换到备用 provider
  -> 返回 JSON
```

今天只是在 HTTP 之前，把“选择”和“测试”这两个基础动作练熟。

## 11. 今天不要做什么

今天先不要做：

- 不写 Controller
- 不写真实 LLM API
- 不写数据库
- 不写鉴权
- 不研究 Spring AI
- 不追求复杂异常处理

你可以稍微快一点，但不要跳过测试。测试是后面做 fallback 的底气。

## 12. 操作清单

按顺序做：

1. 创建 `src/main/java/com/example/llmgateway/learning/LearningExamples.java`
2. 写 `hello` 方法
3. 写 `add` 方法
4. 写 `chooseProvider` 方法
5. 创建 `src/test/java/com/example/llmgateway/learning/LearningExamplesTests.java`
6. 写 4 个测试
7. 运行 `.\mvnw.cmd test`
8. 把结果写进学习日志

注意第 7 步命令实际是：

```powershell
.\mvnw.cmd test
```

## 13. 自测问题

完成后你应该能回答：

1. `public class LearningExamples` 是什么意思？
2. `public String hello(String name)` 里每个词分别表示什么？
3. `return` 做了什么？
4. 为什么字符串比较用 `.equals`？
5. `new LearningExamples()` 是什么？
6. `assertEquals(5, result)` 在验证什么？
7. `chooseProvider("fast")` 为什么返回 `mock-fast-provider`？
8. `chooseProvider("unknown")` 为什么返回 `mock-safe-provider`？
9. 这个练习和后面的模型路由有什么关系？
10. 测试失败时你应该先看哪里？

## 14. 学习日志模板

写到 `docs/learning-log.md`：

```text
### 2026-06-02: Day 2

学习时长：

今天学了什么：

今天改了哪些文件：

我能解释清楚的点：

还不理解的点：

下一步：
```

## 15. Day 2 完成标准

满足这些就算过：

- [ ] `LearningExamples.java` 存在
- [ ] `LearningExamplesTests.java` 存在
- [ ] 至少 4 个测试通过
- [ ] Windows PowerShell 下 `.\mvnw.cmd test` 通过
- [ ] 学习日志写了 Day 2
- [ ] 你能解释 `class`、方法、参数、返回值、`if`、`.equals`、`assertEquals`

注意完成标准里的命令同样以 PowerShell 命令块为准：

```powershell
.\mvnw.cmd test
```
