# LLM Gateway Learning Roadmap

This document preserves the project direction, learning plan, feature scope, and progress checklist. Use it as the source of truth when returning to the project after context loss.

## Current Situation

- Project: `llm-gateway`
- Current stack: Java 21, Spring Boot 3.5.14, Maven
- Current state: minimal Spring Boot skeleton
- Current Java level: beginner
- Existing programming base: first-year C/C++ ability and some TypeScript vibe-coding experience
- Target: build a resume-worthy Java backend project for internship applications

## Environment Status

Last checked on 2026-05-24:

- WSL/Linux side:
  - `java -version` reports OpenJDK 21.0.10.
  - `./mvnw -v` reports Maven running on Java 21.0.10.
  - `javac` is currently not found in `PATH`.
  - `./mvnw test` fails at compile time with `release version 21 not supported`.
- Windows side:
  - `java -version` reports OpenJDK 21.0.8 from `D:\Android_Studio\jbr`.
  - `javac -version` reports 21.0.8.
  - `mvnw.cmd` needs `JAVA_HOME`.
  - With `JAVA_HOME=D:\Android_Studio\jbr`, `mvnw.cmd test` passes.

Recommended action:

- Use the Windows JDK when running the project from this environment.
- In PowerShell, run:

```powershell
Set-Location C:\dev\llm-gateway
$env:JAVA_HOME = "D:\Android_Studio\jbr"
.\mvnw.cmd test
```

- Optionally configure system/user `JAVA_HOME` permanently to avoid setting it every time.

Do not treat the WSL-side test failure as an application code failure. The project currently verifies successfully on Windows with the JDK above.

## Project Goal

Build an OpenAI-compatible LLM Gateway in Java and Spring Boot.

Confirmed target:

> 一个 Spring Boot 实现的 OpenAI-compatible LLM Gateway，支持真实 provider 转发、流式响应、provider fallback、API Key 鉴权、限流、统一错误和请求日志。

The final project should expose OpenAI-compatible APIs and route requests to one or more LLM providers while adding backend gateway features such as authentication, rate limiting, request tracing logs, fallback, streaming, tests, and deployment docs.

## Current MVP Scope

The near-term priority is Milestone 02: a resume-worthy OpenAI-compatible Gateway MVP.

MVP target:

- OpenAI-compatible `/v1/models`
- OpenAI-compatible `/v1/chat/completions`
- One mock provider path
- One real OpenAI-compatible provider path
- Provider configuration in `application.yaml`
- Provider timeout handling
- Automatic fallback when the primary provider fails
- API Key authentication
- Basic in-memory rate limiting
- Unified error responses
- Request ID and request logs
- `stream: true` SSE streaming response
- Runnable from Windows PowerShell
- Verifiable with `curl` and tests

MVP non-goals for now:

- No database
- No admin dashboard
- No Redis distributed rate limiting
- No provider weight routing
- No full usage/cost accounting
- No production Docker Compose requirement yet
- No complete OpenAI protocol coverage beyond the chat/models surface needed for the MVP

The first implementation should favor simple, readable Java over abstractions. The project earns resume value only if the request flow can be explained clearly.

## Resume Target

A strong resume description should eventually look like this:

> Built an LLM API Gateway with Java 21 and Spring Boot, supporting OpenAI-compatible chat APIs, multi-provider adapters, streaming response forwarding, API key authentication, rate limiting, retries, fallback routing, request logging, token/cost statistics, Actuator monitoring, tests, and Docker deployment.

## Project Value

This project is valuable for a Java backend internship because it demonstrates:

- HTTP and REST API design
- JSON request and response modeling
- Java object-oriented design
- Spring Boot dependency injection and configuration
- External API integration
- Authentication and gateway concerns
- Rate limiting and timeout handling
- Error handling and logging
- Streaming response handling
- Persistence and usage statistics
- Unit and integration testing
- Docker-based deployment
- Practical AI application infrastructure

This is stronger than a basic CRUD project if the implementation remains clean and explainable.

## Feasibility

The project is feasible if built in stages.

Recommended scope:

- Do not start by building a general enterprise API gateway.
- Build a focused LLM gateway.
- First make a clean MVP that works.
- Then add gateway features one by one.

Estimated timeline:

- 6-8 weeks if working 3-4 hours per day
- 10-14 weeks if working 1-2 hours per day

## Core Technical Stack

Recommended default stack:

- Language: Java 21
- Framework: Spring Boot
- Build tool: Maven
- API style: REST, OpenAI-compatible
- HTTP client: Spring `RestClient` or Java `HttpClient`
- Test framework: JUnit 5, Spring Boot Test
- Database: PostgreSQL, added after MVP
- Cache/rate limiting: in-memory first, Redis later if needed
- Observability: Spring Boot Actuator, Micrometer
- Deployment: Docker Compose

Avoid adding too many dependencies early. The first goal is understanding and control.

## Learning Strategy

Do not try to finish a long Java course before coding.

Use the project to drive learning:

1. Learn one Java or Spring concept.
2. Immediately apply it inside this project.
3. Keep the project runnable every week.
4. Record completed work in this document.
5. Keep commits small and meaningful.
6. Prefer simple, explainable code over clever abstractions.

The most important interview skill is being able to explain:

- why each module exists
- how a request flows through the system
- how errors are handled
- how external providers are isolated
- how the system behaves under failure

Current milestone:

- [Milestone 02: OpenAI-compatible LLM Gateway MVP](milestone-02-openai-compatible-gateway-mvp.md)

Completed foundation:

- [Milestone 01: Java 零基础入门和项目最小闭环](milestone-01-java-spring-baseline.md)

Learning log:

- [Learning Log](learning-log.md)

## Architecture Direction

Target package structure:

```text
src/main/java/com/example/llmgateway/
  LlmGatewayApplication.java
  api/
    ChatController.java
    ModelController.java
    AdminController.java
  config/
    ProviderProperties.java
    SecurityProperties.java
  domain/
    ChatMessage.java
    ChatCompletionRequest.java
    ChatCompletionResponse.java
    ProviderType.java
  provider/
    LlmProvider.java
    MockProvider.java
    OpenAiCompatibleProvider.java
    ProviderRouter.java
  gateway/
    ApiKeyAuthFilter.java
    RateLimiter.java
    RetryPolicy.java
  usage/
    UsageRecord.java
    UsageService.java
    UsageRepository.java
  common/
    ApiException.java
    ErrorResponse.java
    GlobalExceptionHandler.java
```

This structure may change as the project grows, but it gives a clear direction.

## Suggested Request Flow

```text
Client
  -> API Key authentication
  -> Rate limiting
  -> ChatController
  -> ChatService
  -> ProviderRouter
  -> LlmProvider implementation
  -> External LLM API or MockProvider
  -> Usage logging
  -> Unified response
```

## Phase 0: Project Setup

Goal: make the repository durable and runnable.

Tasks:

- [ ] Initialize git repository.
- [ ] Add `.gitignore`.
- [ ] Add or update `README.md`.
- [ ] Run `./mvnw test`.
- [ ] Add a simple health or ping endpoint.
- [ ] Record how to run the project locally.

Expected result:

- The project has a clean starting point.
- A future reader can run it from the README.

## Phase 1: Java Basics

Goal: learn enough Java to write this project.

Must learn:

- [ ] `class`
- [ ] `interface`
- [ ] `enum`
- [ ] `record`
- [ ] constructor
- [ ] method
- [ ] package and import
- [ ] `List`
- [ ] `Map`
- [ ] `Optional`
- [ ] exception handling
- [ ] lambda basics
- [ ] stream basics
- [ ] Maven dependency basics
- [ ] JUnit test basics

Project exercises:

- [ ] Create `ProviderType` enum.
- [ ] Create request and response records.
- [ ] Create custom exception class.
- [ ] Write one unit test.

## Phase 2: Spring Boot REST Foundation

Goal: build standard REST APIs.

Tasks:

- [ ] Create `ChatController`.
- [ ] Create `ChatService`.
- [ ] Create DTOs for chat requests and responses.
- [ ] Add validation dependency.
- [ ] Add request validation.
- [ ] Add global exception handler.
- [ ] Add configuration properties.
- [ ] Add `/v1/models`.
- [ ] Add a mock `/v1/chat/completions`.

Expected endpoints:

```text
GET  /api/ping
GET  /v1/models
POST /v1/chat/completions
```

## Phase 3: Provider Adapter Layer

Goal: make provider integrations isolated and replaceable.

Tasks:

- [ ] Define `LlmProvider` interface.
- [ ] Implement `MockProvider`.
- [ ] Implement `OpenAiCompatibleProvider`.
- [ ] Add provider configuration in `application.yaml`.
- [ ] Add provider routing logic.
- [ ] Add timeout handling.
- [ ] Add tests for provider selection.

Initial interface idea:

```java
public interface LlmProvider {
    ChatCompletionResponse chat(ChatCompletionRequest request);
    String providerName();
}
```

Later, add streaming support separately.

## Phase 4: Gateway Features

Goal: turn the project from an API demo into a gateway.

Tasks:

- [ ] Add API key authentication.
- [ ] Add unified error format.
- [ ] Add request ID.
- [ ] Add structured logs.
- [ ] Add in-memory rate limiting.
- [ ] Add timeout configuration.
- [ ] Add retry for retryable provider failures.
- [ ] Add fallback provider routing.

Important behavior to define:

- What happens when API key is missing?
- What happens when rate limit is exceeded?
- What happens when the provider times out?
- What happens when the primary provider fails?

## Phase 5: Streaming Responses

Goal: support LLM streaming, which is a major gateway capability.

Tasks:

- [ ] Accept `stream: true` in chat requests.
- [ ] Forward streaming provider responses.
- [ ] Return SSE-compatible chunks.
- [ ] Handle provider stream errors.
- [ ] Handle client disconnects where practical.
- [ ] Add streaming test or manual verification script.

Expected endpoint:

```text
POST /v1/chat/completions
```

Both non-streaming and streaming modes should use this endpoint.

## Phase 6: Persistence and Usage Statistics

Goal: record useful operational data.

Tasks:

- [ ] Add PostgreSQL dependency.
- [ ] Add Docker Compose for PostgreSQL.
- [ ] Create usage record entity.
- [ ] Save request metadata.
- [ ] Save latency.
- [ ] Save model and provider.
- [ ] Save token counts when available.
- [ ] Save status and error information.
- [ ] Add admin usage endpoint.

Possible endpoints:

```text
GET /admin/usage
GET /admin/requests/{id}
```

## Phase 7: Testing, Docs, and Deployment

Goal: make the project credible to reviewers and interviewers.

Tasks:

- [ ] Add unit tests for provider routing.
- [ ] Add unit tests for rate limiting.
- [ ] Add unit tests for API key auth.
- [ ] Add controller integration tests.
- [ ] Add `README.md` architecture section.
- [ ] Add quickstart commands.
- [ ] Add sample curl commands.
- [ ] Add `.env.example`.
- [ ] Add Dockerfile.
- [ ] Add Docker Compose.
- [ ] Add screenshots or demo notes.

## MVP Scope

Finish this first:

- [ ] OpenAI-compatible `/v1/chat/completions`
- [ ] Mock provider
- [ ] One real OpenAI-compatible provider
- [ ] API key authentication
- [ ] Basic in-memory rate limiting
- [ ] Request logging
- [ ] Unified exceptions
- [ ] Provider fallback
- [ ] Streaming response support
- [ ] README quickstart

## Resume Enhancement Scope

Add after the MVP:

- [ ] PostgreSQL usage records
- [ ] Token and cost statistics
- [ ] Actuator metrics
- [ ] Docker Compose
- [ ] Meaningful tests

## Advanced Scope

Only add these if the core project is already solid:

- [ ] Redis distributed rate limiting
- [ ] Provider weight-based routing
- [ ] Admin API for provider configuration
- [ ] Prometheus and Grafana
- [ ] Ollama local model support
- [ ] Optional Spring AI integration

## Weekly Plan

Assuming 3-4 hours per day:

```text
Week 1: Java basics, Maven, simple REST endpoint
Week 2: Spring Boot layering, DTOs, validation, exception handling
Week 3: MockProvider and OpenAI-compatible provider
Week 4: API key auth, rate limiting, logging, retry
Week 5: Streaming responses
Week 6: Database, usage records, statistics
Week 7: Tests, Docker, README
Week 8: Refactor, polish, interview preparation
```

Assuming 1-2 hours per day, stretch this to 10-14 weeks.

## Interview Preparation Notes

Be ready to explain:

- Why this project is a gateway, not just an LLM caller.
- How provider adapters reduce coupling.
- How authentication works.
- How rate limiting works.
- How timeout, retry, and fallback interact.
- How streaming differs from normal JSON responses.
- How usage records are stored.
- What tests prove.
- What tradeoffs were made.

Good interview explanation:

> The gateway exposes an OpenAI-compatible API to clients, then routes requests through authentication, rate limiting, provider selection, and error handling before calling an external LLM provider. Provider-specific details are hidden behind an interface, so the rest of the system does not depend on one vendor. I first implemented a mock provider for testing, then added an OpenAI-compatible provider, streaming, and usage logging.

## Progress Log

Use this section to record major progress.

```text
2026-05-24: Created durable learning roadmap. Project currently contains a minimal Spring Boot skeleton.
2026-05-24: Added README entrypoint and AGENTS.md so future assistant sessions can recover project context.
2026-05-24: Tried ./mvnw test. Verification blocked by local JDK compiler setup: javac is missing and Maven compile fails on Java 21 release target.
2026-05-24: Verified using Windows JDK at D:\Android_Studio\jbr. Command passed: .\mvnw.cmd test with temporary JAVA_HOME set.
2026-06-06: Confirmed project target as an OpenAI-compatible Spring Boot LLM Gateway with real provider forwarding, streaming, provider fallback, API Key authentication, rate limiting, unified errors, and request logs. Added Milestone 02 for the gateway MVP.
```
