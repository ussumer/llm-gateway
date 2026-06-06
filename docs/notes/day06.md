# 项目更加合理的整合一下
## Spring Bean
用Spring来管理对象
为什么这个好:
1. 不让业务类创建对象
2. 不让controller知道太多provider的细节
3. 能更方便的改配置

## 依赖注入是?(简称DI) 
```java
public class ChatService {

    private final ProviderRouter router;

    public ChatService(ProviderRouter router) {
        this.router = router;
    }
}
```
这里 Chatservice是需要ProviderRouter的,但是他不显式的new一个,而是用构造函数声明的方法来说的,这样Spring看到了就会把已经管理的ProviderRounter传进来
## 有关的就是`$Service`
这个告诉Spring,这个类你来创建 管理
```java
@Service
public class ChatService {
}
```
这样的Spring启动的时候扫描到了就会创建一个这个对象
## @Configuration 和 @Bean
就是所谓的配置类
```java
@Bean
public SafeMockProvider safeMockProvider() {
    return new SafeMockProvider();
}

Spring 也会创建并保存一个 SafeMockProvider。

然后：

@Bean
public ProviderRouter providerRouter(
        FastMockProvider fastMockProvider,
        SafeMockProvider safeMockProvider
) {
    return new ProviderRouter(fastMockProvider, safeMockProvider);
}
这个就是看到了我需要两个对象,而这两个对象的有对应的@Bean,那就用这两个Bean带来的构造函数构造的对象
```
## @Primary/@Qualifier
```java
@Bean
public ProviderRouter providerRouter(...) { ... }

@Bean
public ProviderRouter fallbackDemoRouter(...) { ... }
```
如果一个类写了
```java
public ChatService(ProviderRouter router) {
  }
```
这时候就要让Spring知道,我要的是哪个ProviderRouter了
可以用@Primary修饰也可以直接@Qualifier("fallbackDemoRouter")指定
