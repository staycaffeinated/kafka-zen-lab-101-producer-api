package zen.kafka.domain.events;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import zen.kafka.domain.model.Context;
import zen.kafka.domain.model.Product;

class ProductViewedEventTest {

    @Test
    void shouldReturnString() {
        ProductViewedEvent event = getProductViewedEvent();

        String result = event.toString();
        assertThat(result)
                .contains("eventType=")
                .contains("partitionKey=")
                .contains("eventId=")
                .contains("timestamp=")
                .doesNotContain("correlationId=")
                .doesNotContain("sessionId=")
                .doesNotContain("userId=");
    }

    public static ProductViewedEvent getProductViewedEvent() {
        return ProductViewedEvent.builder()
                .product(getProduct())
                .context(getContext())
                .eventType("product.viewed")
                .correlationId("request-134446890434")
                .partitionKey("user_123456789")
                .eventId("event-123456789")
                .sessionId("session-99999999999")
                .timestamp(getTimestamp())
                .userId("usr-123456789")
                .build();
    }

    private static Product getProduct() {
        return Product.builder()
                .productId("product-12345")
                .name("Sneaker")
                .category("Clothing")
                .subCategory("Footwear")
                .brand("Puma")
                .sku(shortUUID())
                .slug(shortUUID())
                .price(BigDecimal.TEN)
                .priceCurrency("USD")
                .imageUrl("example.com/image/shoe.jpg")
                .build();
    }

    private static Context getContext() {
        return Context.builder()
                .pageId("pg-123-abc-678")
                .position(1L)
                .searchQuery("show me products like...")
                .source("some source")
                .referrer("some referrer")
                .build();
    }

    private static String shortUUID() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    private static Instant getTimestamp() {
        return Instant.parse("2026-07-04T10:00:00Z");
    }
}
