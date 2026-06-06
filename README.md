# LLM Gateway

A Java 21 and Spring Boot project for building a resume-worthy LLM API Gateway.

The long-term learning plan, feature roadmap, and progress checklist are stored in:

- [docs/learning-roadmap.md](docs/learning-roadmap.md)
- [docs/milestone-01-java-spring-baseline.md](docs/milestone-01-java-spring-baseline.md)
- [docs/milestone-02-openai-compatible-gateway-mvp.md](docs/milestone-02-openai-compatible-gateway-mvp.md)
- [docs/day-01-project-and-environment.md](docs/day-01-project-and-environment.md)
- [docs/learning-log.md](docs/learning-log.md)
- [docs/day-02-java-minimum-for-routing.md](docs/day-02-java-minimum-for-routing.md)
- [docs/day-03-domain-record-enum.md](docs/day-03-domain-record-enum.md)
- [docs/day-04-provider-router-fallback.md](docs/day-04-provider-router-fallback.md)
- [docs/day-05-spring-api-curl.md](docs/day-05-spring-api-curl.md)
- [docs/day-06-spring-beans-service.md](docs/day-06-spring-beans-service.md)
- [docs/day-07-error-requestid-config.md](docs/day-07-error-requestid-config.md)
- [docs/day-08-validation-v1-api.md](docs/day-08-validation-v1-api.md)
- [docs/day-09-openai-compatible-provider.md](docs/day-09-openai-compatible-provider.md)

Current state:

- Minimal Spring Boot application
- Maven wrapper included
- Roadmap documented

For future coding-agent sessions, repository-specific instructions are stored in:

- [AGENTS.md](AGENTS.md)

Run tests:

```bash
./mvnw test
```

On this machine, prefer the Windows JDK through PowerShell:

```powershell
Set-Location C:\dev\llm-gateway
$env:JAVA_HOME = "D:\Android_Studio\jbr"
.\mvnw.cmd test
```

Known environment note:

- The project targets Java 21.
- WSL currently does not expose `javac` correctly.
- Windows has a working JDK at `D:\Android_Studio\jbr`.
- If `./mvnw test` fails with `release version 21 not supported`, use the Windows command above or configure `JAVA_HOME` permanently.
