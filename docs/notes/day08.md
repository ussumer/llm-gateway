# 做一点更正式的闭环吧
## 添加依赖!
这里有不少校验的修饰器都来自Jakarta Validation,Spring Boot web不会默认给你把这个加入完整的校验starter,你要去pom.xml里面加两行:
```java
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
```
## @NotBlank
```java
import jakarta.validation.constraints.NotBlank;

public record ChatMessage(@NotBlank(message = "role is required") String role,
                          @NotBlank(message = "content is required") String content) {
}
```
这个修饰就是再说,查非空,如果空就抛出异常,然后异常体里面的message就是我设定的内容
## @Valid
这个没有那么直白:
校验 messages 这个 List 时，不要只看 List 本身，
也要继续校验里面每一个 ChatMessage。
## @Valid @RequestBody ChatRequest chatRequest
这个的顺序是Spring MVC定的,也就是说具体是哪个注解先生效,不好说
## Spring MVC
试一下这个Spring MVC集成测试
### @SpringBootTest
启动 Spring Boot 测试上下文。
### @@AutoConfigureMockMvc
让测试可以用 MockMvc 模拟 HTTP 请求。
mockMvc.perform(...)就行了
不用真的启动8080端口
###  😡报错String literal is not properly closed by a double-quote

> 也就是整个文件不是正常的 LF/CRLF 换行，而是老式 CR 换行。Java 的 text block：
> .content("""
>         {
>         }
>         """)
> 对换行很敏感，所以它报：
> String literal is not properly closed by a double-quote
> 你这样修：
> 1. 在 IntelliJ 打开 ChatApiValidationTests.java
> 2. 看右下角行尾格式，如果是 CR，改成 CRLF 或 LF
###  @JsonProperty("owned_by") String ownedBy
简单来说是保持一个在Java是驼峰,json是下划线
~~看上去有点脱裤子放屁了~~
但是保证一个良好而统一的代码命名规范是对的
## 加一个雷霆的/v1/completion
```java
 public static ChatCompletionResponse from(ChatResponse response) {
        return new ChatCompletionResponse("chatcmpl-" + response.requestId(),
                "chat.completion",
                response.model(),
                response.provider(),
                List.of(new ChatCompletionChoice(0,
                        new ChatMessage("assistant",
                                response.content()),
                        "stop")),
                response.requestId());
    }
```
简单来说就是拼字段,拼一个openai 的completion的格式,要加很多之前我们定义的东西