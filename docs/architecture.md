# Architecture

## Overview

`kafka-zen-lab-101-producer-api` is a Spring Boot 4 application that generates synthetic e-commerce click events and publishes them to Apache Kafka. It is organized as a Gradle multi-module project with a single `application` submodule. The internal design follows Hexagonal Architecture (Ports and Adapters), keeping all business logic in a framework-free domain layer while delegating Kafka, HTTP, and fake-data concerns to adapter layers.

---

## Technology Stack

| Concern | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.0.6 |
| Build | Gradle 9.5.1 (multi-module, convention plugins) |
| Messaging | Apache Kafka (spring-kafka, kafka-streams) |
| Fake data | DataFaker 2.5.4 |
| JSON | Jackson (tools.jackson, jackson-datatype-jsr310) |
| API docs | SpringDoc / OpenAPI 3 (springdoc-openapi-starter-webmvc-ui 3.0.3) |
| Code style | Spotless + Palantir Java Format |
| Testing | JUnit 5, Mockito, AssertJ, spring-kafka-test (EmbeddedKafka), Testcontainers |
| Containerization | Jib (OCI image, eclipse-temurin:21-jre-jammy base) |
| Code coverage | JaCoCo (aggregated across unit and integration test suites) |
| Static analysis | SonarQube |

---

## Hexagonal Architecture

The application enforces a strict dependency rule: dependencies point inward. The domain layer at the center has no knowledge of Spring, Kafka, or any adapter. Everything outside the domain communicates with it through ports (Java interfaces).

```
+---------------------------------------------------------------+
|  Adapters (inbound)                                           |
|  REST Controllers, ProductClickEventSupplier (DataFaker)      |
|                       |                                       |
|          +------------v------------------+                    |
|          |  Domain (core)                |                    |
|          |  Events, Model, Ports         |                    |
|          +------------+------------------+                    |
|                       |                                       |
|  Adapters (outbound)  v                                       |
|  EventPublisherAdapter, KafkaSendProtocol, StaticTopicRouter  |
+---------------------------------------------------------------+
```

### Layer Descriptions

#### `domain.events` - Domain Events (Sealed Hierarchy)

The base class `ClickEvent` is an abstract sealed class that permits exactly two concrete subtypes:

- `ProductViewedEvent` - carries a `Product` and a `Context`, representing a user viewing a product. Event type value: `product.viewed`.
- `ProductAddedToCartEvent` - carries a `productId` and a `Map<String, Serializable> metadata`. Event type value: `cart.item.added`.

All event fields are populated by Lombok `@SuperBuilder`. The `partitionKey` field on `ClickEvent` is used as the Kafka message key.

#### `domain.model` - Value Objects

- `Product` - describes a product catalog item (id, sku, name, slug, category, subCategory, brand, price, priceCurrency, isInStock, inventoryCount, ratingAverage, ratingCount, tags, imageUrl).
- `Context` - describes browsing context (pageId, position, source, referrer, searchQuery).

Both are built with Lombok `@Builder` and carry no Spring annotations.

#### `domain.edge.inbound` - Inbound Ports

Interfaces that define what the application can be asked to do:

- `MessageDeliveryUseCase` - declares `publishMessages()` and `publishMessagesForNSeconds(int seconds)`.
- `ClickEventSupplier` - declares factory methods for individual and batch events: `productAddedToCartEvent()`, `productViewedEvent()`, `sampleOfProductViewedEvent(int count)`, `sampleOfProductAddedToCartEvent(int count)`.

#### `domain.edge.outbound` - Outbound Ports

Interfaces that define what the application needs from the outside world:

- `ClickEventPublisher` - declares `publish(ClickEvent event)` and `publishBatch(Iterable<ClickEvent> events)`.
- `ISendProtocol` - low-level wire protocol: `send(String topic, String key, String value)` returns `CompletableFuture<Void>`, plus `flush()` and `close()`.
- `TopicRouter` - route resolution: `route(String eventType)` returns the primary topic name; `dlqTopic()` returns the dead-letter topic name.

#### `application.usecases` - Application Service

`MessageDeliveryService` implements `MessageDeliveryUseCase` and is the sole application-layer class. It:
- Holds a `ClickEventPublisher`, a `ClickEventSupplier`, and a `ScheduledExecutorService` via constructor injection.
- `publishMessages()` calls `sampleOfProductAddedToCartEvent(10)` and `sampleOfProductViewedEvent(10)` then publishes all 20 events.
- `publishMessagesForNSeconds(int seconds)` schedules `publishMessages()` to run repeatedly at the given interval for that many seconds, then cancels the task.

#### `adapters.edge.inbound.rest` - REST Adapters (Driving)

- `MessageDeliveryController` - maps `POST /publish` and `POST /publish/for-seconds/{seconds}` to the `MessageDeliveryUseCase` port. Returns HTTP 400 for non-positive `seconds` values.
- `RootController` - maps `GET /` and returns HTTP 200 with no body.

#### `adapters.edge.inbound.suppliers` - Fake Event Supplier

`ProductClickEventSupplier` implements `ClickEventSupplier` using DataFaker 2.5.4. It generates randomized `Product` and `Context` objects using Faker's commerce, brand, vendor, and department generators. UUIDs are truncated to 8 characters for readable identifiers. The class is a Spring `@Component`.

#### `adapters.edge.outbound.kafka` - Kafka Adapters (Driven)

- `EventPublisherAdapter` implements `ClickEventPublisher`. It resolves the target topic via `TopicRouter.route(eventType)`, serializes the event to JSON via `JsonMapper`, and delegates to `ISendProtocol.send()`. On send failure it writes the same payload to the DLQ topic via `TopicRouter.dlqTopic()`. If the DLQ write also fails it logs a CRITICAL error but does not propagate the exception.
- `KafkaSendProtocol` implements `ISendProtocol` by wrapping `KafkaTemplate<String, String>`. It returns a `CompletableFuture<Void>` and logs partition and offset on success.
- `StaticTopicRouter` implements `TopicRouter`. It always returns `Schema.Topics.CLICK_EVENT_RECEIVED` from `route()` regardless of event type, and `Schema.Topics.CLICK_EVENT_DLQ` from `dlqTopic()`.

#### `adapters.internal.topology` - Topic Management

- `Schema` - utility class with two public constants nested in a `Topics` inner class and a static `allTopics()` factory method. This is the single source of truth for topic names.
- `TopicProvisioner` - Spring `@Component` with a `@PostConstruct` method. On startup it uses a Kafka `AdminClient` to create all topics from `Schema.allTopics()` with 4 partitions and a replication factor of 1. It tolerates `TopicExistsException` silently and logs warnings for other failures. This is intended for local development; production environments should use Terraform, Kubernetes, or an equivalent.

#### `infrastructure.config` - Infrastructure Configuration

- `KafkaAdminConfiguration` - marker `@Configuration` that enables `@EnableKafka`. Delegates all Kafka admin setup to Spring Boot autoconfiguration.
- `KafkaProducerConfiguration` - marker `@Configuration`. The producer is fully autoconfigured from `spring.kafka.producer.*` in `application.yml`.
- `ObjectMapperConfiguration` - defines two Jackson beans: an `ObjectMapper` (modules auto-registered) and a `JsonMapper` with `INDENT_OUTPUT` enabled, used by `EventPublisherAdapter` and `GlobalExceptionHandler`.
- `ExecutorConfig` - creates a `ScheduledExecutorService` with pool size read from `application.executor.thread-pool-size`. Registered with `destroyMethod = "shutdownNow"` for clean shutdown.
- `ApplicationProperties` - `@ConfigurationProperties(prefix = "application")` record binding `defaultPageLimit`, `cors.allowedOrigins`, and `executor.threadPoolSize`.
- `WebMvcConfiguration` - configures CORS from `application.cors.allowed-origins` (defaults to `http://*.localhost`).
- `DateTimeFormatConfiguration`, `LocalDateConverter` - date/time format customization.

#### `infrastructure.advice` - Global Exception Handler

`GlobalExceptionHandler` extends `ResponseEntityExceptionHandler` and converts exceptions to RFC 7807 Problem/JSON responses:

| Exception | HTTP Status |
|---|---|
| `UnprocessableEntityException` | 422 Unprocessable Content |
| `DataIntegrityViolationException` | 422 Unprocessable Content |
| `ConstraintViolationException` | 400 Bad Request |
| `EntityNotFoundException` | 422 Unprocessable Content |
| `SQLException` | 503 Service Unavailable |
| `MethodArgumentTypeMismatchException` | 422 Unprocessable Content |
| `MissingServletRequestParameterException` | 422 Unprocessable Content |
| `RuntimeException` (catch-all) | 500 Internal Server Error |

---

## Request Flow

The following sequence diagram traces a `POST /publish` request end to end.

```mermaid
sequenceDiagram
    participant Client
    participant MessageDeliveryController
    participant MessageDeliveryService
    participant ProductClickEventSupplier
    participant EventPublisherAdapter
    participant StaticTopicRouter
    participant KafkaSendProtocol
    participant KafkaBroker

    Client->>MessageDeliveryController: POST /publish
    MessageDeliveryController->>MessageDeliveryService: publishMessages()
    MessageDeliveryService->>ProductClickEventSupplier: sampleOfProductAddedToCartEvent(10)
    ProductClickEventSupplier-->>MessageDeliveryService: List<ProductAddedToCartEvent> (10 items)
    MessageDeliveryService->>ProductClickEventSupplier: sampleOfProductViewedEvent(10)
    ProductClickEventSupplier-->>MessageDeliveryService: List<ProductViewedEvent> (10 items)
    loop for each of the 20 events
        MessageDeliveryService->>EventPublisherAdapter: publish(ClickEvent)
        EventPublisherAdapter->>StaticTopicRouter: route(eventType)
        StaticTopicRouter-->>EventPublisherAdapter: "kafka-zen.lab-101.traffic-simulator.click-event.received"
        EventPublisherAdapter->>KafkaSendProtocol: send(topic, partitionKey, jsonPayload)
        KafkaSendProtocol->>KafkaBroker: KafkaTemplate.send(topic, key, value)
        KafkaBroker-->>KafkaSendProtocol: RecordMetadata (partition, offset)
        KafkaSendProtocol-->>EventPublisherAdapter: CompletableFuture<Void> (completed)
    end
    MessageDeliveryController-->>Client: HTTP 200 OK (empty body)
```

### Timed Burst Flow (`POST /publish/for-seconds/{seconds}`)

The controller validates that `seconds > 0` and delegates to `MessageDeliveryService.publishMessagesForNSeconds(int seconds)`. This schedules `publishMessages()` on a `ScheduledExecutorService` to run at a fixed rate of `seconds` interval. After `seconds` seconds, a second scheduled task cancels the repeating task.

---

## Kafka Topology

### Topics

| Constant | Topic Name | Purpose |
|---|---|---|
| `Schema.Topics.CLICK_EVENT_RECEIVED` | `kafka-zen.lab-101.traffic-simulator.click-event.received` | Primary topic; receives all published click events |
| `Schema.Topics.CLICK_EVENT_DLQ` | `kafka-zen.lab-101.traffic-simulator.click-event.received.dlq` | Dead-letter queue; receives events that fail primary delivery |

Both topics are auto-created at startup by `TopicProvisioner` with **4 partitions** and a **replication factor of 1**.

### Producer Configuration

Configured via `spring.kafka.producer.*` in `application.yml`:

| Property | Value |
|---|---|
| `key-serializer` | `StringSerializer` |
| `value-serializer` | `StringSerializer` |
| `acks` | `all` |
| `retries` | `3` |
| `retry.backoff.ms` | `1000` |

The message key is the event's `partitionKey` field (format: `user_<8-char-uuid>`). The message value is the JSON-serialized event.

### Dead-Letter Queue Pattern

```mermaid
flowchart LR
    A[EventPublisherAdapter] -->|send| B(click-event.received)
    B -->|success| C[log: Event published]
    B -->|failure| D(click-event.received.dlq)
    D -->|success| E[log: DLQ write ok]
    D -->|failure| F[log CRITICAL: DLQ write failed]
```

Failure handling is asynchronous. The `CompletableFuture` returned by `KafkaSendProtocol.send()` is chained with `.exceptionally()`. If that handler fires, a second `send()` call targets the DLQ topic with the same partition key and payload. A double failure is logged at CRITICAL level but does not throw, ensuring one event's failure does not block others.

---

## Port/Adapter Wiring

Spring Boot dependency injection connects ports to their adapters at runtime. No explicit `@Bean` factory methods are needed because all adapters are annotated with `@Component` or `@Service`.

| Port (interface) | Adapter (implementation) | Layer |
|---|---|---|
| `MessageDeliveryUseCase` | `MessageDeliveryService` | Application |
| `ClickEventSupplier` | `ProductClickEventSupplier` | Inbound adapter |
| `ClickEventPublisher` | `EventPublisherAdapter` | Outbound adapter |
| `ISendProtocol` | `KafkaSendProtocol` | Outbound adapter |
| `TopicRouter` | `StaticTopicRouter` | Outbound adapter |

`MessageDeliveryController` injects `MessageDeliveryUseCase` (not the concrete class). `EventPublisherAdapter` injects `TopicRouter` and `ISendProtocol` (not the concrete classes). This keeps each layer dependent only on interfaces, making individual adapters swappable without touching the domain or application layers.

---

## Testing Strategy

The project uses three test source sets, each with a distinct scope and toolset.

### Unit Tests (`src/test/java`)

Pure unit tests run with `./gradlew test`. Spring context is not loaded; beans are wired manually or via `@MockitoBean` with `@ExtendWith(SpringExtension.class)`.

| Test class | Component under test | Technique |
|---|---|---|
| `ClickEventTest` | `ClickEvent` (sealed hierarchy) | Direct instantiation |
| `ProductViewedEventTest` | `ProductViewedEvent` | Direct instantiation |
| `ProductClickEventSupplierTest` | `ProductClickEventSupplier` | Direct instantiation, `@Nested` grouping |
| `MessageDeliveryControllerTest` | `MessageDeliveryController` | `@MockitoBean MessageDeliveryService`, direct call |
| `RootControllerTest` | `RootController` | Direct call |
| `KafkaEventPublisherTest` | `EventPublisherAdapter` | `@MockitoBean TopicRouter`, `@MockitoBean ISendProtocol`, `@Nested` use-case grouping |
| `KafkaSendProtocolTest` | `KafkaSendProtocol` | `@MockitoBean KafkaTemplate` |
| `StaticTopicRouterTest` | `StaticTopicRouter` | Direct instantiation |
| `TopicProvisionerTest` | `TopicProvisioner` | Mocked `KafkaAdmin` |
| `MessageDeliveryServiceTest` | `MessageDeliveryService` | `@MockitoBean` publisher and scheduler, real `ProductClickEventSupplier` |
| `GlobalExceptionHandlerTest` | `GlobalExceptionHandler` | Direct instantiation |
| `LocalDateConverterTest` | `LocalDateConverter` | Direct instantiation |

Test classes use `@Nested` inner classes to group related scenarios by use case (e.g., `ProductViewedEventUseCases`, `PublishBatchUseCases`, `PublishFailureUseCases`).

### Integration Tests (`src/integrationTest/java`)

Run with `./gradlew integrationTest`. These load the full Spring application context.

| Test class | Scope | Kafka strategy |
|---|---|---|
| `ApplicationIntegrationTest` | Full context smoke test | None (context load only) |
| `KafkaSendProtocolIntegrationTest` | `KafkaSendProtocol` end-to-end | `@EmbeddedKafka`, real `Consumer` |
| `RootControllerIntegrationTest` | `RootController` HTTP layer | None |
| `RootControllerExceptionHandlerIntegrationTest` | `GlobalExceptionHandler` HTTP layer | None |

`KafkaSendProtocolIntegrationTest` uses `@EmbeddedKafka` with the actual topic names from `Schema.Topics`. Bootstrap servers are overridden via `@TestPropertySource` to point at the embedded broker. A raw Kafka `Consumer` reads back messages to assert topic, key, and value.

### testFixtures Source Set

A `testFixtures` source set is available for shared test builders and factories. It has access to DataFaker and the Jakarta Persistence API.

### Code Coverage

JaCoCo runs automatically as part of `./gradlew build`. Two aggregated reports are produced:
- `testCodeCoverageReport` - unit test coverage
- `integrationTestCodeCoverageReport` - integration test coverage

Both are aggregated across all submodules. SonarQube excludes configuration classes, exception classes, the application entry point, and test classes from coverage metrics.
