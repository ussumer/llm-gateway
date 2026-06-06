# java第一章
## pom.xml
类别ts的`package.json`,是核心配置文件
## maven.cmd
是maven项目的wrapper,可以理解为cmake
## java的项目的目录管理
其实是严格的目录文件夹!
## 现在开始关于一个代码
### package 写在第一行?
`package com.example.llmgateway;`
相当于是声明了一个命名空间,写出来的东西就在`com.example.llmgateway`这个包里面,和自己文件夹目录一一对应
### import
就是include别的包里的类啦
### class 是java代码的基本单元
```java
@SpringBootApplication
public class LlmGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(LlmGatewayApplication.class, args);
    }

}
```
* @是注解,spring boot会读取这些东西,你可以类别python的修饰器
* main方法是java代码的总开始
* 里面代码的意思就是,启动`SpringApplication`,读入各种参数
* >启动后，Spring Boot 会：
  >读取配置
  >创建需要的对象
  >启动内置 Web 服务器
  >等待 HTTP 请求
## 稍微详细的看看pom.xml?
```xml
<groupId>com.example</groupId>
<artifactId>llm-gateway</artifactId>
<version>0.0.1-SNAPSHOT</version>
@这是 组织或包名前缀,项目名,项目版本

<java.version>21</java.version>
@这表示项目目标 Java 版本是 21

<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
@这个依赖 可以写 Web 后端接口

<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>
@这个依赖 可以写测试。
```
## JRE和JDK
简单来说,
```
JRE：只能运行 Java 程序。
JDK：可以运行，也可以编译 Java 程序
```
```
JDK中
java.exe
javac.exe
上面是运行器
下面是编译器
```
## JAVA_HOME
就是一个环境变量,出JDK的安装位置
## test文件何为?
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
1. `import org.junit.jupiter.api.Test;`
引入 JUnit 的 @Test 注解。
JUnit 是 Java 常用测试框架。

2. `import org.springframework.boot.test.context.SpringBootTest;`
引入 Spring Boot 的测试注解@SpringBootTest
表示这个测试会加载 Spring Boot 应用上下文。
3. 定义的测试类和测试方法
这个方法体是空的,但是仍然有意义
>> 只要 Spring Boot 应用上下文能成功加载，这个测试就通过。
## Spring Boot 是什么
这是一个后端常用的框架,接收HTTP对象,返回json,管理service对象,简单来说是一个java web后端应用的框架