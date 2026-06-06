# Day 1: 从零认识 Java 项目、Maven、Spring Boot 和运行环境

这是一份可以直接阅读的 Day 1 学习文档。

今天不要急着写 LLM Gateway 功能。你现在的任务是先建立“我打开了一个 Java 后端项目，我知道它大概怎么组织、怎么启动、怎么测试”的第一层认知。

如果你今天能把这份文档读完，并且能跑通测试、写下学习日志，Day 1 就合格。

## 0. 今天到底要学什么

你现在面对的是一个 Java 后端项目。它不是一个单独的 `.java` 文件，而是一个工程。

一个工程通常包含：

- 源代码
- 测试代码
- 配置文件
- 依赖声明
- 构建脚本
- 文档

在 C/C++ 里，你可能会接触 `.c`、`.cpp`、`.h`、`Makefile`、`CMakeLists.txt`。Java 里的 Maven 项目也类似，只是它有自己固定的目录结构和构建方式。

今天你要建立的核心心智模型是：

```text
Java 源代码
  -> Maven 编译
  -> Maven 运行测试
  -> Spring Boot 启动应用
  -> 浏览器或 HTTP 客户端访问接口
```

你今天只需要走到：

```text
Java 源代码
  -> Maven 编译
  -> Maven 运行测试成功
```

如果还能理解 Spring Boot 入口类，那就很好。

## 1. Java 项目不是散装文件

先看当前项目根目录：

```text
C:\dev\llm-gateway
```

你应该能看到类似：

```text
pom.xml
mvnw
mvnw.cmd
src/
docs/
README.md
AGENTS.md
```

这些文件分别有不同职责。

### `pom.xml`

这是 Maven 项目的核心配置文件。

可以粗略理解成 Java 世界里的“项目说明书 + 依赖清单 + 构建配置”。

它告诉 Maven：

- 这个项目叫什么
- 用哪个 Java 版本
- 依赖哪些库
- 怎么编译
- 怎么测试
- 怎么打包

你现在不用看懂全部 XML。Day 1 只看几个关键点。

### `mvnw` 和 `mvnw.cmd`

这是 Maven Wrapper。

Wrapper 的意思是“包装器”。它的作用是：即使你电脑上没有全局安装 Maven，也可以用项目自带的脚本下载并运行合适版本的 Maven。

在 Windows 里你主要用：

```text
mvnw.cmd
```

在 Linux/WSL/macOS 里一般用：

```text
./mvnw
```

你当前机器上，WSL 侧 Java 编译环境不完整，所以我们优先使用 Windows PowerShell 跑：

```powershell
.\mvnw.cmd test
```

### `src/`

这是源码目录。

Maven 项目默认约定：

```text
src/main/java       正式 Java 代码
src/main/resources  正式配置文件
src/test/java       测试 Java 代码
```

这个约定很重要。Java 后端项目一般不是随便把文件放在哪都行。

### `docs/`

这是我们为学习过程添加的文档目录。

你后面会在这里留下：

- 学习日志
- milestone
- 每日学习材料
- 设计说明
- 面试复盘

这对简历项目很有价值，因为它证明你不是只复制代码，而是在持续学习和沉淀。

## 2. 当前项目的真实结构

当前核心结构是：

```text
src/
  main/
    java/
      com/
        example/
          llmgateway/
            LlmGatewayApplication.java
    resources/
      application.yaml
  test/
    java/
      com/
        example/
          llmgateway/
            LlmGatewayApplicationTests.java
```

先记住这三个位置：

```text
src/main/java
src/main/resources
src/test/java
```

如果你只记住一句话：

```text
正式代码放 main，测试代码放 test，配置文件放 resources。
```

## 3. Java 的 package 是什么

打开这个文件：

```text
src/main/java/com/example/llmgateway/LlmGatewayApplication.java
```

第一行是：

```java
package com.example.llmgateway;
```

`package` 可以理解成 Java 的命名空间。

它解决的问题是：世界上可能有很多人都写了一个叫 `Application` 或 `User` 的类，如果没有命名空间，就容易冲突。

`com.example.llmgateway` 是当前项目的基础包名。

它和文件夹路径对应：

```text
com.example.llmgateway
```

对应：

```text
com/example/llmgateway
```

所以这个类放在：

```text
src/main/java/com/example/llmgateway/
```

这不是巧合。Java 项目通常要求 package 和目录结构匹配。

你以后新增类时，也会放在这个基础包下面，例如：

```text
com.example.llmgateway.api
com.example.llmgateway.service
com.example.llmgateway.domain
```

## 4. Java 的 import 是什么

在入口类里你会看到：

```java
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
```

`import` 表示“我要使用别的包里的类”。

比如：

```java
SpringApplication.run(...)
```

这里的 `SpringApplication` 不是你写的类，而是 Spring Boot 提供的类，所以要 import。

你可以先把它理解成 C/C++ 里的 `#include`，但它们不完全一样。

粗略类比：

```cpp
#include <vector>
```

Java 里类似：

```java
import java.util.List;
```

Day 1 只需要知道：看到 `import`，就是当前文件要用别处定义的类。

## 5. class 是什么

入口文件里有：

```java
public class LlmGatewayApplication {
}
```

`class` 是 Java 代码最基本的组织单位之一。

Java 是强面向对象语言。大多数代码都写在类里。

你可以先把 class 理解成：

```text
一组数据和方法的集合。
```

当前的 `LlmGatewayApplication` 这个类几乎不放业务逻辑，只负责启动 Spring Boot 应用。

## 6. main 方法是什么

入口类里最重要的是：

```java
public static void main(String[] args) {
    SpringApplication.run(LlmGatewayApplication.class, args);
}
```

Java 程序从 `main` 方法开始执行。

先不用完全理解每个关键字，但你需要有一个直觉：

```text
main 方法是程序入口。
```

这和 C/C++ 的：

```cpp
int main() {
}
```

地位类似。

区别是 Java 的 main 写法固定成：

```java
public static void main(String[] args)
```

Day 1 不要求你解释 `static` 和 `String[] args` 的全部细节。先记住：这是 Java 程序入口。

## 7. 注解是什么

入口类上方有：

```java
@SpringBootApplication
```

`@Something` 这种东西叫注解，英文是 annotation。

注解可以给类、方法、字段添加额外信息。

你可以暂时理解成：

```text
给框架看的标记。
```

`@SpringBootApplication` 的意思是：

```text
这是一个 Spring Boot 应用的启动类。
```

Spring Boot 看到这个标记后，会做很多自动配置和扫描工作。

你今天不需要理解自动配置内部机制，只需要知道：

```text
这个注解让 Spring Boot 知道从这里启动。
```

## 8. SpringApplication.run 做了什么

这行代码：

```java
SpringApplication.run(LlmGatewayApplication.class, args);
```

大概意思是：

```text
启动 Spring Boot 应用。
```

启动后，Spring Boot 会：

- 读取配置
- 创建需要的对象
- 启动内置 Web 服务器
- 等待 HTTP 请求

你以后写 Controller 时，Spring Boot 会自动发现它们，然后把 HTTP 请求交给对应方法处理。

今天你只需要知道：

```text
没有这行代码，Spring Boot 应用就不会启动。
```

## 9. Maven 是什么

Maven 是 Java 项目里非常常见的构建工具。

它帮你做这些事：

- 下载第三方库
- 编译 Java 源码
- 运行测试
- 打包成 jar
- 管理项目版本

你可以粗略类比：

```text
Maven = C/C++ 里的 Make/CMake + 包管理的一部分能力
```

但 Maven 有更强的约定。

例如它默认知道：

```text
src/main/java 是正式代码
src/test/java 是测试代码
```

所以你不需要每次手动告诉它哪些文件要编译。

## 10. pom.xml 里现在有什么

打开：

```text
pom.xml
```

你会看到：

```xml
<groupId>com.example</groupId>
<artifactId>llm-gateway</artifactId>
<version>0.0.1-SNAPSHOT</version>
```

粗略理解：

- `groupId`：组织或包名前缀
- `artifactId`：项目名
- `version`：项目版本

再看：

```xml
<java.version>21</java.version>
```

这表示项目目标 Java 版本是 21。

再看依赖：

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
```

这个依赖让你可以写 Web 后端接口。

再看：

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>
```

这个依赖让你可以写测试。

`scope` 是 `test`，表示这个依赖主要用于测试代码。

## 11. JDK 和 JRE 的区别

这个对你当前很重要，因为我们已经遇到了 WSL 侧环境问题。

简单说：

```text
JRE：只能运行 Java 程序。
JDK：可以运行，也可以编译 Java 程序。
```

Maven 要编译项目，所以它需要 JDK。

你的 Windows 侧有可用 JDK：

```text
D:\Android_Studio\jbr
```

里面有：

```text
java.exe
javac.exe
```

`java` 是运行器。

`javac` 是编译器。

如果只有 `java` 没有 `javac`，通常说明环境不完整，Maven 编译会出问题。

这就是为什么我们优先使用 Windows PowerShell，而不是当前 WSL 环境。

## 12. JAVA_HOME 是什么

`JAVA_HOME` 是一个环境变量。

它告诉很多 Java 工具：

```text
JDK 安装在哪里。
```

你的项目现在可以临时这样设置：

```powershell
$env:JAVA_HOME = "D:\Android_Studio\jbr"
```

这只对当前 PowerShell 窗口有效。

关闭窗口后，下次还要再设置一次，除非你把它配置成系统环境变量。

Day 1 先用临时设置就够了。

## 13. 用 PowerShell 跑测试

打开 Windows PowerShell。

进入项目目录：

```powershell
Set-Location C:\dev\llm-gateway
```

设置 JDK：

```powershell
$env:JAVA_HOME = "D:\Android_Studio\jbr"
```

查看 Maven wrapper 使用的 Java：

```powershell
.\mvnw.cmd -v
```

然后跑测试：

```powershell
.\mvnw.cmd test
```

如果成功，你会看到：

```text
BUILD SUCCESS
```

还有类似：

```text
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
```

这句话非常重要。

它表示：

- 跑了 1 个测试
- 失败 0 个
- 错误 0 个
- 跳过 0 个

也就是说：当前项目至少能被 Maven 编译，并且 Spring Boot 测试能启动。

## 14. 第一次 Maven 下载很多东西是正常的

第一次运行：

```powershell
.\mvnw.cmd test
```

你可能看到很多：

```text
Downloading from central: ...
```

这是 Maven 在下载依赖。

Java 项目不会把所有第三方库都复制进你的仓库，而是通过 `pom.xml` 声明依赖，然后 Maven 从远程仓库下载到本机缓存。

Windows 侧缓存一般在：

```text
C:\Users\你的用户名\.m2\repository
```

下载完一次后，后面会快很多。

## 15. 测试文件在干什么

打开：

```text
src/test/java/com/example/llmgateway/LlmGatewayApplicationTests.java
```

你会看到：

```java
package com.example.llmgateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class LlmGatewayApplicationTests {

    @Test
    void contextLoads() {
    }

}
```

逐行看。

```java
package com.example.llmgateway;
```

表示这个测试类属于同一个基础包。

```java
import org.junit.jupiter.api.Test;
```

引入 JUnit 的 `@Test` 注解。

JUnit 是 Java 常用测试框架。

```java
import org.springframework.boot.test.context.SpringBootTest;
```

引入 Spring Boot 的测试注解。

```java
@SpringBootTest
```

表示这个测试会加载 Spring Boot 应用上下文。

```java
class LlmGatewayApplicationTests {
}
```

定义一个测试类。

```java
@Test
void contextLoads() {
}
```

定义一个测试方法。

方法体是空的，但是它仍然有意义：

```text
只要 Spring Boot 应用上下文能成功加载，这个测试就通过。
```

如果 Spring 配置错了、依赖缺了、启动类有问题，这个测试可能失败。

所以它是一个最基础的“项目能启动吗”的测试。

## 16. Spring Boot 是什么

Spring Boot 是 Java 后端常用框架。

你以后写 LLM Gateway，主要靠它做：

- 接收 HTTP 请求
- 返回 JSON
- 管理 Service 对象
- 读取配置
- 做测试
- 暴露健康检查

你可以先把 Spring Boot 理解成：

```text
帮你快速启动一个 Java Web 后端应用的框架。
```

在没有 Spring Boot 的情况下，你要手动处理很多 Web 服务器、配置、对象创建问题。

Spring Boot 把很多默认配置准备好了，所以新项目可以很快跑起来。

Day 1 不要求你掌握 Spring Boot，只要求你认识它在项目里的入口。

## 17. IntelliJ IDEA 今天怎么用

用 IntelliJ IDEA 打开：

```text
C:\dev\llm-gateway
```

注意：打开整个项目根目录，不要只打开 `src`。

打开后你要做几件事：

1. 等 IntelliJ 识别 Maven 项目。
2. 找到 Project 面板。
3. 展开 `src/main/java`。
4. 打开 `LlmGatewayApplication.java`。
5. 展开 `src/test/java`。
6. 打开 `LlmGatewayApplicationTests.java`。
7. 打开 `pom.xml`。

如果 IDEA 提示选择 JDK，选择 Java 21。

如果能看到 `D:\Android_Studio\jbr` 或 IntelliJ/JetBrains Runtime 的 JDK 21，可以先用它。

## 18. 今天你不需要理解的东西

今天看到不懂的东西很多，这是正常的。

这些暂时跳过：

- `static` 的完整含义
- `String[] args` 的完整含义
- Spring Bean 生命周期
- 依赖注入原理
- Tomcat 是什么
- Maven 生命周期细节
- XML schema 是什么
- 注解底层原理
- HTTP Controller 写法
- LLM API 协议

你的原则是：

```text
先建立项目全局地图，再逐个深入。
```

Day 1 不追求把每个词都学透。

## 19. 今天必须记住的 10 句话

1. Java 项目不是散装 `.java` 文件，而是有固定结构的工程。
2. Maven 负责下载依赖、编译代码、运行测试。
3. `pom.xml` 是 Maven 项目的核心配置文件。
4. `src/main/java` 放正式代码。
5. `src/test/java` 放测试代码。
6. `src/main/resources` 放配置文件。
7. `package` 要和目录结构大致对应。
8. `main` 方法是 Java 程序入口。
9. `@SpringBootApplication` 标记 Spring Boot 启动类。
10. `BUILD SUCCESS` 表示当前构建和测试成功。

## 20. Day 1 操作清单

按顺序做：

- [ ] 用 IntelliJ IDEA 打开 `C:\dev\llm-gateway`
- [ ] 打开 `pom.xml`
- [ ] 找到 `<java.version>21</java.version>`
- [ ] 找到 `spring-boot-starter-web`
- [ ] 找到 `spring-boot-starter-test`
- [ ] 打开 `LlmGatewayApplication.java`
- [ ] 找到 `main` 方法
- [ ] 找到 `@SpringBootApplication`
- [ ] 打开 `application.yaml`
- [ ] 打开 `LlmGatewayApplicationTests.java`
- [ ] 找到 `@SpringBootTest`
- [ ] 找到 `@Test`
- [ ] 在 PowerShell 设置 `JAVA_HOME`
- [ ] 运行 `.\mvnw.cmd test`
- [ ] 看到 `BUILD SUCCESS`
- [ ] 写学习日志

## 21. 自测问题

读完后，不看文档，试着回答：

1. `pom.xml` 是干什么的？
2. `mvnw.cmd` 是干什么的？
3. 为什么当前项目要用 JDK，不是只用 JRE？
4. `src/main/java` 和 `src/test/java` 有什么区别？
5. `LlmGatewayApplication.java` 为什么重要？
6. `main` 方法有什么作用？
7. `@SpringBootApplication` 大概是什么意思？
8. `@SpringBootTest` 大概是什么意思？
9. `BUILD SUCCESS` 说明了什么？
10. 为什么第一次 Maven 运行会下载很多东西？

如果你能说出大概意思，不需要完全标准，就算通过。

## 22. 学习日志模板

打开：

```text
docs/learning-log.md
```

写入类似下面的内容：

```text
### 2026-05-24 Day 1

学习时长：
例如 1.5 小时

今天学了什么：
- Java 项目不是单个文件，而是 Maven 工程
- pom.xml 是 Maven 配置文件
- src/main/java 放正式代码
- src/test/java 放测试代码
- LlmGatewayApplication 是 Spring Boot 启动入口
- Windows 侧需要设置 JAVA_HOME 到 D:\Android_Studio\jbr

今天改了哪些文件：
- docs/learning-log.md

我能解释清楚的点：
- main 方法是 Java 程序入口
- Maven 可以运行测试
- BUILD SUCCESS 表示构建和测试成功

还不理解的点：
- 例如 static 是什么
- 例如 SpringApplication.run 内部做了什么

下一步：
- Day 2 学 Java 最小语法，写第一个普通 Java 类和测试
```

日志不用写得漂亮，但要真实。

## 23. Day 1 完成标准

满足下面所有条件，Day 1 才算完成：

- [ ] 我能打开完整项目根目录
- [ ] 我能找到 Spring Boot 入口类
- [ ] 我能找到 Maven 配置文件
- [ ] 我能说出正式代码和测试代码放在哪里
- [ ] 我能在 Windows PowerShell 运行 `.\mvnw.cmd test`
- [ ] 我看到了 `BUILD SUCCESS`
- [ ] 我写了 Day 1 学习日志

完成后进入 Day 2：Java 最小语法。

