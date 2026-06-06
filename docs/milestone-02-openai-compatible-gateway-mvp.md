# Milestone 02: OpenAI-compatible LLM Gateway MVP

这个 milestone 是项目从 Java/Spring 基础练习，进入真正简历项目的阶段。

固定目标：

> 一个 Spring Boot 实现的 OpenAI-compatible LLM Gateway，支持真实 provider 转发、流式响应、provider fallback、API Key 鉴权、限流、统一错误和请求日志。

这个目标是后续学习和功能拆分的主线。后面每一天的任务都应该服务于这条主线，而不是扩散成通用 CRUD、后台管理系统或大而全的企业网关。

协作方式仍然不变：

```text
助手写学习方案、实现步骤、验收标准和错误定位。
用户自己一步一步实现代码。
除非用户明确要求，助手不直接替用户写功能代码。
```

## 0. 当前状态

截至 Day 8，项目已经具备：

- Spring Boot 基础项目结构
- `ChatController -> ChatService -> ProviderRouter -> Provider` 分层
- mock fast provider
- mock safe provider
- provider fallback demo
- requestId
- 统一 `ErrorResponse`
- 基础请求日志
- `application.yaml` 最小配置
- 请求校验
- `GET /v1/models`
- 最小 OpenAI 风格 `POST /v1/chat/completions`
- MockMvc 测试和 PowerShell 测试命令

Day 9 开始进入 provider adapter：

- [Day 9: OpenAI-compatible Provider 适配器、配置和超时](day-09-openai-compatible-provider.md)

## 1. Milestone 02 总目标

完成后，项目应该能做到：

```text
客户端
  -> API Key 鉴权
  -> in-memory 限流
  -> POST /v1/chat/completions
  -> 请求校验和 requestId
  -> ProviderRouter
  -> 真实 OpenAI-compatible provider
  -> 失败时 fallback 到备用 provider
  -> 非 streaming 返回 OpenAI-style JSON
  -> stream=true 返回 SSE 流式响应
  -> 全链路统一错误和日志
```

这个 milestone 完成后，项目可以作为简历项目的核心 MVP。

## 2. MVP 范围

必须完成：

- [ ] OpenAI-compatible `GET /v1/models`
- [ ] OpenAI-compatible `POST /v1/chat/completions`
- [ ] request validation
- [ ] 统一错误响应
- [ ] requestId
- [ ] 请求日志
- [ ] mock provider
- [ ] real OpenAI-compatible provider
- [ ] provider 配置化：base URL、API key、model、timeout
- [ ] provider HTTP timeout
- [ ] provider error -> `GatewayException`
- [ ] provider fallback
- [ ] API Key 鉴权
- [ ] in-memory rate limiting
- [ ] non-streaming chat completion
- [ ] `stream: true` SSE 流式响应
- [ ] curl 验证脚本或文档
- [ ] 单元测试和集成测试覆盖核心链路

## 3. 暂不纳入 Milestone 02

暂时不做：

- 不做 PostgreSQL usage records
- 不做 Redis 分布式限流
- 不做 admin dashboard
- 不做动态 provider 管理 API
- 不做 Prometheus/Grafana
- 不做 Docker Compose 生产化部署
- 不做复杂成本统计
- 不做多租户
- 不做 provider 权重路由

这些放到 Milestone 03 或后续增强阶段。

## 4. 推荐阶段拆分

### Step 1: Provider Adapter

目标：让真实 provider 细节被隔离。

任务：

- [ ] 新增 `OpenAiCompatibleProvider`
- [ ] 使用 Spring `RestClient`
- [ ] 配置 base URL、API key、model、timeout
- [ ] 外部 OpenAI-style response 转内部 `ChatResponse`
- [ ] provider 错误转 `GatewayException`
- [ ] 用 `MockRestServiceServer` 测试 URL、header、response mapping

对应学习文件：

- [Day 9: OpenAI-compatible Provider 适配器、配置和超时](day-09-openai-compatible-provider.md)

### Step 2: Provider Routing

目标：把真实 provider 接进主请求链路。

任务：

- [ ] `ProviderRouter` 支持真实 provider
- [ ] 用配置决定 primary provider
- [ ] primary 失败时 fallback 到 safe provider
- [ ] fallback 时打 warn 日志
- [ ] 测试 primary success
- [ ] 测试 primary failure fallback
- [ ] 测试所有 provider 失败时返回统一错误

### Step 3: API Key Authentication

目标：让 gateway 不再是裸接口。

任务：

- [ ] 新增 `gateway` 包
- [ ] 新增 API key 配置
- [ ] 新增 auth filter 或 interceptor
- [ ] 支持 `Authorization: Bearer ...`
- [ ] 缺失 key 返回 401
- [ ] 错误 key 返回 401
- [ ] 正确 key 放行
- [ ] health endpoint 是否跳过鉴权要明确
- [ ] 添加测试

### Step 4: In-memory Rate Limiting

目标：实现最小限流能力。

任务：

- [ ] 新增 in-memory rate limiter
- [ ] 按 API key 计数
- [ ] 配置窗口时间和最大请求数
- [ ] 超限返回 429
- [ ] 日志记录 rate limit hit
- [ ] 添加测试

### Step 5: Streaming

目标：支持 `stream: true`。

任务：

- [ ] `ChatRequest` 支持 `stream`
- [ ] 同一个 `/v1/chat/completions` 同时支持普通 JSON 和 SSE
- [ ] provider adapter 支持转发 streaming response
- [ ] 返回 `text/event-stream`
- [ ] 处理 provider stream error
- [ ] 用 curl 验证 streaming
- [ ] 添加可维护的测试或手动验证文档

### Step 6: Polish and Docs

目标：让项目能被面试官快速理解。

任务：

- [ ] README 增加架构说明
- [ ] README 增加 quickstart
- [ ] README 增加 curl 示例
- [ ] README 增加环境变量说明
- [ ] README 增加错误响应示例
- [ ] README 增加 streaming 示例
- [ ] 增加 `.env.example`
- [ ] 清理无用代码和命名不一致
- [ ] 确保 Windows PowerShell 下测试通过

## 5. Milestone 02 验收标准

完成条件：

- [ ] Windows PowerShell 下 `.\mvnw.cmd test` 通过
- [ ] `GET /v1/models` 可用
- [ ] `POST /v1/chat/completions` non-streaming 可用
- [ ] `POST /v1/chat/completions` streaming 可用
- [ ] 无 API key 请求返回 401
- [ ] 超出限流返回 429
- [ ] provider 失败时能 fallback
- [ ] 所有错误使用统一 `ErrorResponse`
- [ ] 正常响应和错误响应都有 requestId
- [ ] 日志能通过 requestId 串起请求路径
- [ ] README 能指导别人启动、配置、curl 验证
- [ ] 你能画出并解释完整请求链路

## 6. 简历表述目标

Milestone 02 完成后，简历可以写成：

> Built an OpenAI-compatible LLM Gateway with Java 21 and Spring Boot, supporting real provider forwarding, streaming chat completions, provider fallback, API key authentication, in-memory rate limiting, unified error responses, request tracing logs, and automated tests.

中文版解释：

> 使用 Java 21 和 Spring Boot 实现 OpenAI-compatible LLM Gateway，支持真实模型 provider 转发、流式响应、provider fallback、API Key 鉴权、内存限流、统一错误响应、requestId 日志追踪和自动化测试。

## 7. 面试必须能解释的问题

完成这个 milestone 后，你要能回答：

```text
1. 为什么这是 gateway，不只是普通 LLM 调用？
2. 请求从 Controller 到 provider 的完整链路是什么？
3. provider adapter 隔离了哪些外部 API 细节？
4. fallback 在什么情况下发生？
5. API Key 鉴权在哪里做，为什么不写在 Controller 里？
6. rate limiter 按什么维度限流？
7. streaming 和普通 JSON response 在代码结构上有什么不同？
8. timeout、provider error、fallback 和统一错误响应怎么配合？
9. requestId 如何贯穿日志和响应？
10. 当前实现有哪些取舍，后续如何扩展到 Redis/PostgreSQL/Docker？
```

