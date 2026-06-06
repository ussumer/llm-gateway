# day4也太简单了!直接开day5吧
## 开始,spring controller
这是HTTP请求进入java代码的入口
主要就是各种修饰器的应用
```java
@RestController
public class HealthController {

    @GetMapping("/api/health")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }
    @PostMapping("/api/chat")
    public ChatResponse chat(@RequestBody ChatRequest request) {
        return router.route(request);
    }
}
```
`@RestController`告诉 Spring：这个类是一个 REST API Controller。
`@GetMapping("/api/health")`告诉 Spring：HTTP GET /api/health 请求交给这个方法处理。
POST 通常用来提交数据。
`@RequestBody ChatRequest request`把 HTTP 请求体里的 JSON 转成 ChatRequest 对象。
比如说:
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
就会去试着对应转化为:
```java
new ChatRequest("fast", List.of(new ChatMessage("user", "hello")))
```
对应你record里面的定义