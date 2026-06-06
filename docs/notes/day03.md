# 第三篇章
## enum 枚举类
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
1. 这个枚举类确定了你可以做的选项就只有`FAST`和`SAFE`两个,其他的会报错
2. 这两个选项都有一个对应的字符串参数
3. private不让外边访问,final表示赋值后不再改变
4. 然后是构造方法 这个让你的选择保存下来
5. 最后是公开方法,让外部读的
## record 简单数据对象
```java
public record ChatMessage(String role, String content) {
}
```
这句话会自动生成：

构造方法
role() 方法
content() 方法
equals
hashCode
toString
也就是说,你可以用record来维护一个map:
```java
public record ChatRequest(String model, List<ChatMessage> messages) {
}
```
比散装的好些?
## List.of是?
```java
List<ChatMessage> messages = List.of(
    new ChatMessage("system", "You are helpful."),
    new ChatMessage("user", "hello")
);
```
就是一个初始化手段了
