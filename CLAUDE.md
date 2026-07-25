# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

```bash
# Build (also runs spotlessApply, unit tests, and integration tests)
./gradlew build

# Unit tests only
./gradlew test

# Integration tests only
./gradlew integrationTest

# Run a single test class
./gradlew test --tests "zen.kafka.adapters.outbound.messaging.KafkaEventPublisherTest"

# Run a single nested test class
./gradlew test --tests "zen.kafka.adapters.outbound.messaging.KafkaEventPublisherTest\$ProductAddedToCartEventUseCases"

# Apply code formatting (Palantir Java Format via Spotless)
./gradlew spotlessApply

# Check formatting without applying
./gradlew spotlessCheck

# Start the app locally (requires Kafka on localhost:9092)
./gradlew bootRun

# Build Docker image via Jib (no Docker daemon needed)
./gradlew jibDockerBuild

# Check for dependency updates
./gradlew dependencyUpdates

# Build + SonarQube coverage export (configure gradle.properties first)
./gradlew clean build sonar
```

API docs when running locally:
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Architecture

Hexagonal (ports-and-adapters) architecture under the `zen.kafka` root package.

### Layer map

| Package | Role |
|---|---|
| `domain.events` | Immutable sealed event hierarchy (`ClickEvent`, `ProductViewedEvent`, `ProductAddedToCartEvent`) — all fields `final` |
| `domain.model` | Value object records (`Product`, `Context`) |
| `application.port.in` | Inbound ports — `MessageDeliveryUseCase`, `ClickEventSupplier` |
| `application.port.out` | Outbound ports — `ClickEventPublisher`, `MessageBrokerPort`, `TopicRouter` |
| `application.services` | `MessageDeliveryService` — orchestrates supplier → publisher flow, supports scheduled burst publishing |
| `adapters.inbound.rest` | REST controllers (`MessageDeliveryController`, `RootController`) |
| `adapters.inbound.suppliers` | `ProductClickEventSupplier` — generates fake events via DataFaker |
| `adapters.outbound.messaging` | Kafka adapters: `EventPublisherAdapter` (implements `ClickEventPublisher`), `KafkaSendProtocol` (implements `MessageBrokerPort`), `StaticTopicRouter` (implements `TopicRouter`) |
| `adapters.outbound.messaging.topology` | `TopicProvisioner` (auto-creates topics on startup via `@PostConstruct`), `Schema` (topic name constants) |
| `infrastructure.config` | Spring config beans, Kafka producer/admin config, ObjectMapper, executor, date converters |
| `infrastructure.advice` | `GlobalExceptionHandler` |

### Data flow

```
POST /publish
  → MessageDeliveryController
  → MessageDeliveryUseCase (MessageDeliveryService)
  → ClickEventSupplier.sample*() → List<ClickEvent>
  → ClickEventPublisher.publish() (EventPublisherAdapter)
  → TopicRouter.route(eventType) → topic name
  → MessageBrokerPort.send(topic, key, payload) (KafkaSendProtocol → KafkaTemplate)
  → on failure: MessageBrokerPort.send(dlqTopic, ...)
```

### Kafka topics

Defined in `Schema.Topics` (never hardcode topic strings elsewhere):
- `kafka-zen.lab-101.traffic-simulator.click-event.received` — primary topic
- `kafka-zen.lab-101.traffic-simulator.click-event.received.dlq` — dead letter queue

Topics are auto-created at startup (`TopicProvisioner`). This is intentional for local dev; production uses Terraform/Kubernetes.

### Testing conventions

- Unit tests in `src/test/java` — use `@Nested` inner classes to group use cases
- Integration tests in `src/integrationTest/java` — separate Gradle source set
- Kafka integration tests use Spring's `@EmbeddedKafka` (not Testcontainers); Testcontainers is available for other use cases
- `src/testFixtures` provides shared test builders/fixtures across test source sets
- Both test types run on `./gradlew build` / `./gradlew check`

### Build conventions

Custom Gradle convention plugins live in `gradle/plugins/java-conventions/src/main/groovy/`:
- `buildlogic.spotless` — Palantir Java Format, auto-applied on `build`/`check`
- `buildlogic.integration-test` — defines the `integrationTest` JVM test suite
- `buildlogic.jacoco` — JaCoCo coverage (unit + integration)
- `buildlogic.lint` — Nebula lint

Java version set in `.java-version` (default: 17). Jib Docker image uses `eclipse-temurin:21-jre-jammy`.
