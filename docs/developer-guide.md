# Developer Guide

## Prerequisites

| Tool | Version            | Notes                                                                                                                                  |
|---|--------------------|----------------------------------------------------------------------------------------------------------------------------------------|
| Java | 21                 | Pinned in `.java-version` at the project root. The Gradle toolchain will download JDK 21 automatically if it is not found on the path. |
| Gradle | 9.5.1              | Use the included wrapper (`./gradlew`); do not install Gradle separately.                                                              |
| Apache Kafka | Any recent version | Required only for `./gradlew bootRun`. Integration tests use `@EmbeddedKafka` and do not need a running broker.                        |
| Docker | Any recent version | Required only for `./gradlew jibDockerBuild`.                                                                                          |

---

## Local Development Setup

### 1. Clone and verify Java version

```bash
git clone <repository-url>
cd kafka-zen-lab-101-producer-api
cat .java-version   # should print: 21
```

### 2. Start Kafka locally

The application expects Kafka at `localhost:9092`. The simplest option is Docker Compose with the Confluent Platform image, but any Kafka broker on the same address works.

```bash
# Minimal single-node Kafka using Docker
docker run -d \
  --name kafka \
  -p 9092:9092 \
  -e KAFKA_NODE_ID=1 \
  -e KAFKA_PROCESS_ROLES=broker,controller \
  -e KAFKA_LISTENERS=PLAINTEXT://:9092,CONTROLLER://:9093 \
  -e KAFKA_ADVERTISED_LISTENERS=PLAINTEXT://localhost:9092 \
  -e KAFKA_CONTROLLER_LISTENER_NAMES=CONTROLLER \
  -e KAFKA_LISTENER_SECURITY_PROTOCOL_MAP=CONTROLLER:PLAINTEXT,PLAINTEXT:PLAINTEXT \
  -e KAFKA_CONTROLLER_QUORUM_VOTERS=1@localhost:9093 \
  -e KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR=1 \
  -e KAFKA_TRANSACTION_STATE_LOG_REPLICATION_FACTOR=1 \
  -e KAFKA_TRANSACTION_STATE_LOG_MIN_ISR=1 \
  apache/kafka:latest
```

### 3. Run the application

```bash
./gradlew bootRun
```

`TopicProvisioner` creates the two required topics at startup if they do not already exist. The application listens on port 8080.

### 4. Verify the application is running

```bash
curl http://localhost:8080/
# Expected: HTTP 200, empty body

curl -X POST http://localhost:8080/publish
# Expected: HTTP 200; 20 events are sent to Kafka
```

Swagger UI is available at http://localhost:8080/swagger-ui/index.html.

---

## Gradle Commands

All commands are run from the project root. The Gradle wrapper (`./gradlew`) handles downloading the correct Gradle version.

| Command | Description |
|---|---|
| `./gradlew build` | Full build: compiles, applies Spotless formatting, runs unit tests, runs integration tests, and produces JaCoCo coverage reports. |
| `./gradlew test` | Runs unit tests only (`src/test/java`). Does not run Spotless or integration tests. |
| `./gradlew integrationTest` | Runs integration tests only (`src/integrationTest/java`). Does not require a running Kafka broker (uses `@EmbeddedKafka`). |
| `./gradlew check` | Runs Spotless, unit tests, integration tests, and JaCoCo report aggregation. Equivalent to `build` minus the `assemble` step. |
| `./gradlew bootRun` | Starts the Spring Boot application in place. Requires Kafka on `localhost:9092`. |
| `./gradlew jibDockerBuild` | Builds a Docker image tagged `kafka-lab-001-producer-api:latest` and `kafka-lab-001-producer-api:0.0.1` using the eclipse-temurin:21-jre-jammy base image. Does not require a local Docker daemon (Jib builds directly into the Docker daemon socket). |
| `./gradlew spotlessApply` | Applies Palantir Java Format, removes unused imports, orders imports, converts leading tabs to 4 spaces, and trims trailing whitespace. Runs automatically as part of `build` and `check`. |
| `./gradlew spotlessCheck` | Checks formatting without modifying files. Fails the build if any file is unformatted. |
| `./gradlew sonar` | Runs SonarQube analysis. Requires `sonar.host.url` and `sonar.token` to be set (see SonarQube Setup below). |
| `./gradlew dependencies` | Prints the full dependency tree for all configurations. |
| `./gradlew dependencyUpdates` | Reports which dependencies have newer versions available (via the ben-manes versions plugin). |

---

## Code Conventions

### Java Formatting — Spotless and Palantir Java Format

All Java source files are formatted by [Spotless](https://github.com/diffplug/spotless) using the [Palantir Java Format](https://github.com/palantir/palantir-java-format) style. Formatting is enforced on every `build` and `check` invocation.

Rules applied (from `buildlogic.spotless.gradle`):

- Palantir Java Format
- Unused imports removed
- Imports ordered alphabetically
- Leading tabs converted to 4 spaces
- Trailing whitespace trimmed
- `@formatter:off` / `@formatter:on` toggles are respected

Do not configure your IDE formatter to conflict with Palantir Java Format. If your IDE applies a different formatter on save, `spotlessApply` will reformat the file when you next run `build`.

To suppress formatting for a block of generated or intentionally unusual code, use:

```java
// @formatter:off
... code exempt from Spotless ...
// @formatter:on
```

### Test Structure — `@Nested` Classes

Unit tests use `@Nested` inner classes to group scenarios by use case. This produces readable test reports and makes it easy to locate tests for a specific behavior. Each inner class is named after the behavior it covers, typically with a suffix of `UseCases`.

```java
class EventPublisherAdapterTest {

    @Nested
    class ProductViewedEventUseCases {
        @Test
        void shouldPublishProductViewedEvent() { ... }

        @Test
        void shouldPublishProductViewedEventToCorrectTopic() { ... }
    }

    @Nested
    class PublishFailureUseCases {
        @Test
        void shouldRouteToDeadLetterQueue_whenPublishFails() { ... }

        @Test
        void shouldNotThrow_whenDlqWriteAlsoFails() { ... }
    }
}
```

### Topic Name Convention — `Schema.Topics`

**All Kafka topic names must be referenced through `Schema.Topics` constants.** Never write a topic name as a string literal in production code or tests.

```java
// Correct
messageProducer.send(Schema.Topics.CLICK_EVENT_RECEIVED, key, payload);

// Incorrect — do not do this
messageProducer.send("kafka-zen.lab-101.traffic-simulator.click-event.received", key, payload);
```

This ensures that renaming a topic requires only a single change in `Schema.Topics`, and that `@EmbeddedKafka` annotations in tests automatically stay in sync with production topic names:

```java
@EmbeddedKafka(
    partitions = 1,
    topics = {Schema.Topics.CLICK_EVENT_RECEIVED, Schema.Topics.CLICK_EVENT_DLQ})
```

### Lombok Usage

Lombok annotations are used throughout. Key conventions:

- Domain events use `@SuperBuilder` with `@Getter` on the base `ClickEvent` class and all subtypes.
- Domain model classes (`Product`, `Context`) use `@Builder` and `@Getter`.
- Application services and adapters use `@RequiredArgsConstructor` for constructor injection of `final` fields.
- `@Slf4j` is used for logging wherever needed.

### Dependency Injection

Constructor injection is the only injection style used. All injected fields are `final`. `@Autowired` is not used directly; Lombok `@RequiredArgsConstructor` generates the constructor.

---

## How to Add a New Event Type

This walkthrough adds a hypothetical `ProductRemovedFromCartEvent` as a new concrete subtype of `ClickEvent`.

### Step 1: Create the domain event class

Add the new class in `application/src/main/java/acme/labs/domain/events/`.

```java
package acme.labs.domain.events;

import lombok.Getter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

/**
 * Fired when a user removes a product from their cart.
 * Event type value: "cart.item.removed"
 */
@Getter
@SuperBuilder
@ToString(callSuper = true)
public final class ProductRemovedFromCartEvent extends ClickEvent {

    private String productId;
    private String reason;
}
```

Update the `permits` clause on `ClickEvent` to include the new type:

```java
public abstract sealed class ClickEvent
    permits ProductViewedEvent, ProductAddedToCartEvent, ProductRemovedFromCartEvent {
```

### Step 2: Add a factory method to `ClickEventSupplier`

Add the new method signatures to the `ClickEventSupplier` interface in `domain.edge.inbound`:

```java
public interface ClickEventSupplier {
    ProductAddedToCartEvent productAddedToCartEvent();
    ProductViewedEvent productViewedEvent();
    ProductRemovedFromCartEvent productRemovedFromCartEvent();  // new

    List<ProductViewedEvent> sampleOfProductViewedEvent(int count);
    List<ProductAddedToCartEvent> sampleOfProductAddedToCartEvent(int count);
    List<ProductRemovedFromCartEvent> sampleOfProductRemovedFromCartEvent(int count);  // new
}
```

### Step 3: Implement the factory method in `ProductClickEventSupplier`

In `adapters.edge.inbound.suppliers.ProductClickEventSupplier`, add:

```java
@Override
public ProductRemovedFromCartEvent productRemovedFromCartEvent() {
    String userId = shortUUID();
    return ProductRemovedFromCartEvent.builder()
            .productId(getProductId())
            .reason("user_removed")
            .eventType("cart.item.removed")
            .correlationId("request-" + shortUUID())
            .partitionKey("user_" + userId)
            .eventId("event-" + shortUUID())
            .sessionId("session-" + shortUUID())
            .timestamp(getTimestamp())
            .userId("usr-" + userId)
            .build();
}

@Override
public List<ProductRemovedFromCartEvent> sampleOfProductRemovedFromCartEvent(int count) {
    return sample(count, this::productRemovedFromCartEvent);
}
```

### Step 4: Publish the new event in `MessageDeliveryService`

`MessageDeliveryService.publishMessages()` currently publishes 10 of each existing event type. Add the new type:

```java
public void publishMessages() {
    clickEventSupplier.sampleOfProductAddedToCartEvent(10).forEach(publisher::publish);
    clickEventSupplier.sampleOfProductViewedEvent(10).forEach(publisher::publish);
    clickEventSupplier.sampleOfProductRemovedFromCartEvent(10).forEach(publisher::publish);  // new
}
```

No change is required in `EventPublisherAdapter`, `StaticTopicRouter`, or `KafkaSendProtocol`. The existing routing logic passes all event types to `Schema.Topics.CLICK_EVENT_RECEIVED`.

### Step 5: Write tests

**Unit test for the supplier** — add a `@Nested` class to `ProductClickEventSupplierTest`:

```java
@Nested
class ProductRemovedFromCartEventUseCases {
    @Test
    void shouldGenerateValidProductRemovedFromCartEvent() {
        var event = supplier.productRemovedFromCartEvent();
        assertThat(event).isNotNull();
        assertThat(event.getProductId()).isNotNull();
        assertThat(event.getReason()).isEqualTo("user_removed");
    }

    @Test
    void shouldGenerateValidSampleOfProductRemovedFromCartEvent() {
        var events = supplier.sampleOfProductRemovedFromCartEvent(5);
        assertThat(events).hasSize(5);
    }
}
```

**Unit test for the service** — update `MessageDeliveryServiceTest.shouldPublishMessages()`:

```java
@Test
void shouldPublishMessages() {
    serviceUnderTest.publishMessages();
    verify(mockPublisher, times(10)).publish(any(ProductAddedToCartEvent.class));
    verify(mockPublisher, times(10)).publish(any(ProductViewedEvent.class));
    verify(mockPublisher, times(10)).publish(any(ProductRemovedFromCartEvent.class));
}
```

### Step 6: Update API documentation

Add the new event's JSON schema to `docs/api-reference.md` following the same pattern as `ProductAddedToCartEvent`.

---

## SonarQube Setup

The project is pre-configured to publish analysis results to a SonarQube instance. The Sonar project key and name are set in `application/build.gradle`:

```
sonar.projectKey = kafka-lab-001-producer-api
sonar.projectName = kafka-lab-001-producer-api
```

To run analysis, provide the server URL and authentication token either as environment variables or Gradle properties:

```bash
./gradlew sonar \
  -Dsonar.host.url=http://localhost:9000 \
  -Dsonar.token=<your-token>
```

Or add them to `~/.gradle/gradle.properties`:

```
systemProp.sonar.host.url=http://localhost:9000
systemProp.sonar.token=<your-token>
```

The `sonar` task depends on `jacocoTestReport` so coverage data is always current before analysis runs. The following classes are excluded from coverage metrics by the `buildlogic.sonar-jacoco.gradle` convention plugin:

- `**/Exception.java`
- `**/*Test*.java`
- `**/*IT.java`
- `**/*Application.java`
- `**/*Config.java`
- `**/*Configuration.java`
- `**/*Initializer.java`
- `**/*TablePopulator.java`
- `**/ResourceIdTrait.java`
- `**/ResourceIdentity.java`

---

## Project Structure Reference

```
kafka-zen-lab-101-producer-api/
├── .java-version                    # pins Java 21 for the Gradle toolchain
├── build.gradle                     # root build: Nebula lint, Sonar, JaCoCo aggregation
├── settings.gradle                  # defines rootProject.name and includes :application
├── gradle/
│   ├── libs.versions.toml           # version catalog (single source of dependency versions)
│   └── plugins/
│       └── java-conventions/
│           └── src/main/groovy/
│               ├── buildlogic.application-conventions.gradle
│               ├── buildlogic.docker.gradle
│               ├── buildlogic.integration-test.gradle
│               ├── buildlogic.jacoco.gradle
│               ├── buildlogic.java-conventions.gradle
│               ├── buildlogic.lint.gradle
│               ├── buildlogic.sonar-jacoco.gradle
│               ├── buildlogic.spotless.gradle
│               ├── buildlogic.subproject-configurations.gradle
│               └── buildlogic.testing.gradle
└── application/
    ├── build.gradle                 # module build: Spring Boot, Jib, Sonar project config
    └── src/
        ├── main/
        │   ├── java/acme/labs/
        │   │   ├── Application.java
        │   │   ├── adapters/
        │   │   │   ├── edge/inbound/rest/
        │   │   │   │   ├── MessageDeliveryController.java
        │   │   │   │   └── RootController.java
        │   │   │   ├── edge/inbound/suppliers/
        │   │   │   │   └── ProductClickEventSupplier.java
        │   │   │   ├── edge/outbound/kafka/
        │   │   │   │   ├── EventPublisherAdapter.java
        │   │   │   │   ├── KafkaSendProtocol.java
        │   │   │   │   └── StaticTopicRouter.java
        │   │   │   └── internal/topology/
        │   │   │       ├── Schema.java
        │   │   │       └── TopicProvisioner.java
        │   │   ├── application/usecases/
        │   │   │   └── MessageDeliveryService.java
        │   │   ├── common/exceptions/
        │   │   │   └── UnprocessableEntityException.java
        │   │   ├── domain/
        │   │   │   ├── edge/inbound/
        │   │   │   │   ├── ClickEventSupplier.java
        │   │   │   │   └── MessageDeliveryUseCase.java
        │   │   │   ├── edge/outbound/
        │   │   │   │   ├── ClickEventPublisher.java
        │   │   │   │   ├── ISendProtocol.java
        │   │   │   │   └── TopicRouter.java
        │   │   │   ├── events/
        │   │   │   │   ├── ClickEvent.java
        │   │   │   │   ├── ProductAddedToCartEvent.java
        │   │   │   │   └── ProductViewedEvent.java
        │   │   │   └── model/
        │   │   │       ├── Context.java
        │   │   │       └── Product.java
        │   │   └── infrastructure/
        │   │       ├── advice/
        │   │       │   └── GlobalExceptionHandler.java
        │   │       ├── config/
        │   │       │   ├── ApplicationProperties.java
        │   │       │   ├── DateTimeFormatConfiguration.java
        │   │       │   ├── ExecutorConfig.java
        │   │       │   ├── KafkaAdminConfiguration.java
        │   │       │   ├── KafkaProducerConfiguration.java
        │   │       │   ├── LocalDateConverter.java
        │   │       │   ├── ObjectMapperConfiguration.java
        │   │       │   └── WebMvcConfiguration.java
        │   │       └── profiles/
        │   │           └── SpringProfiles.java
        │   └── resources/
        │       └── application.yml
        ├── test/java/acme/labs/     # unit tests
        │   ├── adapters/...
        │   ├── application/...
        │   ├── domain/...
        │   └── infrastructure/...
        ├── integrationTest/java/acme/labs/   # integration tests
        │   ├── ApplicationIntegrationTest.java
        │   ├── adapters/edge/outbound/kafka/
        │   │   └── KafkaSendProtocolIntegrationTest.java
        │   ├── adapters/edge/inbound/rest/
        │   │   ├── RootControllerIntegrationTest.java
        │   │   └── RootControllerExceptionHandlerIntegrationTest.java
        │   └── infrastructure/config/
        │       └── ContainerConfiguration.java
        └── testFixtures/java/       # shared test builders (testFixtures source set)
```

---

## Spring Profiles

Defined in `profiles.infrastructure.zen.kafka.SpringProfiles`:

| Constant | Value | When used |
|---|---|---|
| `SpringProfiles.PRODUCTION` | `prod` | Production deployments |
| `SpringProfiles.TEST` | `test` | Unit test context overrides |
| `SpringProfiles.INTEGRATION_TEST` | `integration-test` | Integration test context overrides |

To activate a profile at runtime:

```bash
./gradlew bootRun --args='--spring.profiles.active=prod'
```

---

## Key Configuration Properties

All configurable values are in `application/src/main/resources/application.yml`. The most commonly changed properties for local development are:

| Property | Default | Description |
|---|---|---|
| `spring.kafka.bootstrap-servers` | `localhost:9092` | Kafka broker address |
| `server.port` | `8080` | HTTP listener port |
| `application.executor.thread-pool-size` | `5` | Pool size for the `ScheduledExecutorService` used by timed burst publishing |
| `application.cors.allowed-origins` | `http://*.localhost` | CORS allowed origin pattern |
| `application.default-page-limit` | `25` | Default page size for pageable queries |
| `logging.level.root` | `INFO` | Root log level |

To override a property without editing `application.yml`, pass it as a JVM argument:

```bash
./gradlew bootRun --args='--spring.kafka.bootstrap-servers=kafka-host:9092 --server.port=9090'
```
