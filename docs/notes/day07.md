# 总算是有一章干的事情稍微多一点了
## 做一个自己的错误响应
### 然后什么是`extends`
就是继承
**但是注意,Java只有单继承**
*  和implement什么差别?
> 这个是父类的一个特殊版本,而implement本质只是承诺我一定要实现的功能
> implement可以对多个
## 一个不能被new的类
你可以直接对着构造函数,定义为`private`
## static 修辞一个方法?
这个方法属于类本身，不属于某一个对象实例。
**上面这两点都是对于一个直接调用的工具类来展开的:**
```java
public final class RequestIds {

    private RequestIds() {
    }

    public static String newRequestId() {
        return UUID.randomUUID().toString();
    }
}
  就可以直接:
  String id = RequestIds.newRequestId();
```
## SLF4J日志API的严肃学习
是一套Spring boot为你配置好的一套日志实现和配置
具体的
### Logger 日志对象
* debug  调试信息，平时不一定打开
* info   正常业务信息，比如请求进来了
* warn   有异常情况但系统还能继续，比如 fallback 发生
* error  严重错误，比如所有 provider 都失败debug:
### LoggerFactory 创建Logger
```java
private static final Logger log = LoggerFactory.getLogger(ChatController.class);
```
这就是创建了一个属于Chatcontroller的日志器,传`ChatController.class`是因为日志输出的时候可以标记来源类
具体的
* private 确立只给当前类用
* static 属于这个类本身而不是某个对象
* final 赋值之后不再换成别的
## @RestControllerAdvice 全局异常解释器
简单来说,这个是Spring来解决异常的位置
### @ExceptionHandler
```java
    @ExceptionHandler(GatewayException.class)
```
这个就是说,我下面这个函数是处理GatewayException里面发生的异常的

### ResponseEntity<ErrorResponse>是?
这是一种HTTP响应,body的类型是 ErrorResponse
举个例子:
```java
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(RequestIds.newRequestId(),"BAD_REQUEST","Request body is invalid"));

```
响应码: 400 Bad Request
响应体: ErrorResponse 对象，会被 Spring 转成 JSON
### HttpMessageNotReadableException
这个一般是Spring读不懂的错误,可能是请求体的json格式问题,所以说我要来自己定义一下这个响应