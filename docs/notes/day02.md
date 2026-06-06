# 这里就是第二章了
## java类
1. 先明确package
2. java对象通常用new创建:
    ```java
    LearningExamples examples = new LearningExamples();
    ```
3. 自己写一个基本类然后试试test
~~故意错一个试试~~
    >[ERROR] Failures:
    >[ERROR]   LearningExamplesTests.helloReturnsGreeting:12 expected: <Hello, Java!> but was: <hello java>
    >[INFO]
    >[ERROR] Tests run: 4, Failures: 1, Errors: 0, Skipped: 0
    >[INFO]
    >[INFO] ------------------------------------------------------------------------
    >[INFO] BUILD FAILURE
    >[INFO] ------------------------------------------------------------------------
    >[INFO] Total time:  9.831 s
    >[INFO] Finished at: 2026-06-02T17:06:19+08:00
    >[INFO] ------------------------------------------------------------------------
    
**当然正确的就很清晰了** 

    >[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 3.851 s -- in com.example.llmgateway.LlmGatewayApplicationTests
    >[INFO]
    >[INFO] Results:
    >[INFO]
    >[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
    >[INFO]
    >[INFO] ------------------------------------------------------------------------
    >[INFO] BUILD SUCCESS
    >[INFO] ------------------------------------------------------------------------
    >[INFO] Total time:  8.538 s
    >[INFO] Finished at: 2026-06-02T17:07:06+08:00
    >[INFO] ------------------------------------------------------------------------