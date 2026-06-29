# API Reference

## Interactive Documentation

SpringDoc / OpenAPI 3 is enabled by default. With the application running locally:

| Resource | URL |
|---|---|
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| OpenAPI JSON | http://localhost:8080/api-docs |

Both endpoints are active in all profiles. There is no authentication required.

---

## REST Endpoints

### Health and Root

#### `GET /`

Returns an empty HTTP 200 response. Used as a liveness probe and to confirm the application is reachable.

**Request body:** none

**Response:**

| Status | Condition | Body |
|---|---|---|
| 200 OK | Always | empty |

---

### Event Publishing

Base path: `/publish`

#### `POST /publish`

Generates and publishes a single batch of fake click events to Kafka. The batch consists of 10 `ProductAddedToCartEvent` records and 10 `ProductViewedEvent` records (20 events total). Publishing is fire-and-forget; the HTTP response is returned as soon as the send calls are submitted to the `KafkaTemplate`.

**Request body:** none

**Response:**

| Status | Condition | Body |
|---|---|---|
| 200 OK | Events submitted to Kafka successfully | empty |
| 500 Internal Server Error | Unexpected runtime error | RFC 7807 Problem/JSON |

**Example request:**

```
POST http://localhost:8080/publish
```

**Example response (200):**

```
HTTP/1.1 200 OK
Content-Length: 0
```

---

#### `POST /publish/for-seconds/{seconds}`

Repeatedly publishes batches of fake click events for the given duration. Each batch (10 `ProductAddedToCartEvent` + 10 `ProductViewedEvent`) is submitted on a schedule where the interval between runs is `seconds` seconds. After `seconds` seconds have elapsed, the repeating task is cancelled.

**Path parameters:**

| Parameter | Type | Required | Description |
|---|---|---|---|
| `seconds` | `int` | Yes | Duration in seconds. Must be greater than 0. |

**Request body:** none

**Response:**

| Status | Condition | Body |
|---|---|---|
| 200 OK | Valid `seconds` value; task scheduled | empty |
| 400 Bad Request | `seconds` is 0 or negative | empty |
| 422 Unprocessable Content | `seconds` cannot be parsed as an integer | RFC 7807 Problem/JSON |

**Example request:**

```
POST http://localhost:8080/publish/for-seconds/30
```

**Example response (200):**

```
HTTP/1.1 200 OK
Content-Length: 0
```

**Example response (400 — invalid seconds):**

```
HTTP/1.1 400 Bad Request
Content-Length: 0
```

---

## Error Response Format

All error responses follow RFC 7807 Problem/JSON (`application/problem+json`). The `GlobalExceptionHandler` handles all exceptions before they reach the client.

**Schema:**

```json
{
  "type": "about:blank",
  "title": "string — human-readable summary",
  "status": 422,
  "detail": "string — exception message"
}
```

For `ConstraintViolationException`, the response includes an additional `errors` array:

```json
{
  "type": "about:blank",
  "title": "string",
  "status": 400,
  "detail": "string",
  "errors": [
    {
      "reason": "string — constraint message",
      "invalid value": "string — the rejected value",
      "class": "string — simple class name",
      "method": "string — property path"
    }
  ]
}
```

---

## Kafka Topics

### Primary Topic

**Name:** `kafka-zen.lab-101.traffic-simulator.click-event.received`

**Constant:** `Schema.Topics.CLICK_EVENT_RECEIVED`

**Partitions:** 4 (auto-created by `TopicProvisioner`)

**Replication factor:** 1

**Purpose:** Receives all click events produced by this application.

**Message format:**

- **Key:** String — the event's `partitionKey` field (format: `user_<8-char-uuid>`, e.g. `user_3f7b9d2a`)
- **Value:** JSON string — the serialized `ClickEvent` subtype
- **Key serializer:** `org.apache.kafka.common.serialization.StringSerializer`
- **Value serializer:** `org.apache.kafka.common.serialization.StringSerializer`

---

### Dead-Letter Topic

**Name:** `kafka-zen.lab-101.traffic-simulator.click-event.received.dlq`

**Constant:** `Schema.Topics.CLICK_EVENT_DLQ`

**Partitions:** 4 (auto-created by `TopicProvisioner`)

**Replication factor:** 1

**Purpose:** Receives events that could not be delivered to the primary topic. `EventPublisherAdapter` routes here when `KafkaSendProtocol.send()` completes exceptionally. The key and payload are preserved from the original send attempt.

---

## Event Message Schemas

All events serialized to JSON include the fields from the `ClickEvent` base class plus the fields specific to each subtype. Jackson module auto-registration handles `Instant` serialization (ISO-8601 strings). The `JsonMapper` used for serialization has `INDENT_OUTPUT` enabled.

### `ProductViewedEvent`

Event type value: `product.viewed`

```json
{
  "eventId": "event-3f7b9d2a",
  "eventType": "product.viewed",
  "timestamp": "2026-06-29T14:23:01Z",
  "userId": "usr-3f7b9d2a",
  "sessionId": "session-1a2b3c4d",
  "correlationId": "request-5e6f7a8b",
  "partitionKey": "user_3f7b9d2a",
  "product": {
    "productId": "P-9c0d1e2f",
    "sku": "a1b2c3d4",
    "name": "Nike Air Max 10",
    "slug": "e5f6a7b8",
    "category": "Footwear",
    "subCategory": "LeatherGoods",
    "brand": "Nike",
    "price": 129.99,
    "priceCurrency": "USD",
    "inStock": true,
    "inventoryCount": null,
    "ratingAverage": null,
    "ratingCount": null,
    "tags": null,
    "imageUrl": "example.com/image/c9d0e1f2.jpg"
  },
  "context": {
    "pageId": "pg-g3h4i5j6",
    "position": 1,
    "source": "some vendor",
    "referrer": "some referrer",
    "searchQuery": "show me products like..."
  }
}
```

**`ClickEvent` base fields:**

| Field | Type | Description |
|---|---|---|
| `eventId` | String | Unique event identifier (format: `event-<8-char-uuid>`) |
| `eventType` | String | Discriminator for the event subtype |
| `timestamp` | Instant | ISO-8601 UTC timestamp of event creation |
| `userId` | String | Identifies the user (format: `usr-<8-char-uuid>`); excluded from `toString()` |
| `sessionId` | String | Identifies the session (format: `session-<8-char-uuid>`); excluded from `toString()` |
| `correlationId` | String | Trace identifier (format: `request-<8-char-uuid>`); excluded from `toString()` |
| `partitionKey` | String | Used as the Kafka message key (format: `user_<8-char-uuid>`) |

**`ProductViewedEvent` additional fields:**

| Field | Type | Description |
|---|---|---|
| `product` | `Product` | Product that was viewed |
| `context` | `Context` | Browsing context at the time of the view |

**`Product` fields:**

| Field | Type | Description |
|---|---|---|
| `productId` | String | Product identifier (format: `P-<8-char-uuid>`) |
| `sku` | String | Stock-keeping unit |
| `name` | String | Product name (DataFaker commerce product name) |
| `slug` | String | URL slug |
| `category` | String | Top-level category (DataFaker commerce department) |
| `subCategory` | String | Sub-category (DataFaker commerce material + "Goods") |
| `brand` | String | Brand name (DataFaker commerce brand) |
| `price` | BigDecimal | Price amount |
| `priceCurrency` | String | ISO 4217 currency code (`USD`) |
| `isInStock` | boolean | Availability flag |
| `inventoryCount` | Long | Units available |
| `ratingAverage` | BigDecimal | Average rating |
| `ratingCount` | BigInteger | Number of ratings |
| `tags` | Set\<String\> | Descriptive tags |
| `imageUrl` | String | Product image URL |

**`Context` fields:**

| Field | Type | Description |
|---|---|---|
| `pageId` | String | Page identifier (format: `pg-<8-char-uuid>`) |
| `position` | Long | Position on the page (currently always `1`) |
| `source` | String | Traffic source (DataFaker commerce vendor) |
| `referrer` | String | Referring page or campaign (`"some referrer"`) |
| `searchQuery` | String | User's search terms (`"show me products like..."`) |

---

### `ProductAddedToCartEvent`

Event type value: `cart.item.added`

```json
{
  "eventId": "event-3f7b9d2a",
  "eventType": "cart.item.added",
  "timestamp": "2026-06-29T14:23:01Z",
  "userId": "usr-3f7b9d2a",
  "sessionId": "session-1a2b3c4d",
  "correlationId": "request-5e6f7a8b",
  "partitionKey": "user_3f7b9d2a",
  "productId": "P-9c0d1e2f",
  "metadata": {
    "key1": "value1",
    "key2": "value2"
  }
}
```

**`ProductAddedToCartEvent` additional fields:**

| Field | Type | Description |
|---|---|---|
| `productId` | String | Product identifier (format: `P-<8-char-uuid>`) |
| `metadata` | Map\<String, Serializable\> | Arbitrary key-value context (currently `{"key1":"value1","key2":"value2"}`) |

---

## Actuator Endpoints

Spring Boot Actuator is included. Health probes are enabled:

| Endpoint | URL | Purpose |
|---|---|---|
| Health | http://localhost:8080/actuator/health | Liveness/readiness probe |
| Health liveness | http://localhost:8080/actuator/health/liveness | Kubernetes liveness probe |
| Health readiness | http://localhost:8080/actuator/health/readiness | Kubernetes readiness probe |
