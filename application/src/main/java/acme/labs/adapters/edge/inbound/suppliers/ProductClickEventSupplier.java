package acme.labs.adapters.edge.inbound.suppliers;

import acme.labs.domain.edge.in.ClickEventSupplier;
import acme.labs.domain.events.ProductAddedToCartEvent;
import acme.labs.domain.events.ProductViewedEvent;
import acme.labs.domain.model.Context;
import acme.labs.domain.model.Product;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.stream.Stream;
import lombok.extern.slf4j.Slf4j;
import net.datafaker.Faker;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class ProductClickEventSupplier implements ClickEventSupplier {

    public static final Faker faker = new Faker();

    @Override
    public ProductAddedToCartEvent productAddedToCartEvent() {
        String userId = shortUUID();
        return ProductAddedToCartEvent.builder()
                .productId(getProductId())
                .metadata(getMetadata())
                .eventType("cart.item.added")
                .correlationId("request-" + shortUUID())
                .partitionKey("user_" + userId)
                .eventId("event-" + shortUUID())
                .sessionId("session-" + shortUUID())
                .timestamp(getTimestamp())
                .userId("usr-" + userId)
                .build();
    }

    @Override
    public ProductViewedEvent productViewedEvent() {
        String userId = shortUUID();
        return ProductViewedEvent.builder()
                .product(getProduct())
                .context(getContext())
                .eventType("product.viewed")
                .correlationId("request-" + shortUUID())
                .partitionKey("user_" + userId)
                .eventId("event-" + shortUUID())
                .sessionId("session-" + shortUUID())
                .timestamp(getTimestamp())
                .userId("usr-" + userId)
                .build();
    }

    @Override
    public Iterable<ProductViewedEvent> sampleOfProductViewedEvent(int count) {
        return sample(count, this::productViewedEvent);
    }

    @Override
    public Iterable<ProductAddedToCartEvent> sampleOfProductAddedToCartEvent(int count) {
        return sample(count, this::productAddedToCartEvent);
    }

    private <T> List<T> sample(int count, Supplier<T> factory) {
        return Stream.generate(factory).limit(Math.max(count, 0)).toList();
    }

    private String getProductId() {
        return "P-" + shortUUID();
    }

    private Map<String, Serializable> getMetadata() {
        return Map.of("key1", "value1", "key2", "value2");
    }

    private Product getProduct() {
        return Product.builder()
                .productId(getProductId())
                .name(faker.commerce().productName())
                .category(faker.commerce().department())
                .subCategory(faker.commerce().material() + "Goods")
                .brand(faker.commerce().brand())
                .sku(shortUUID())
                .slug(shortUUID())
                .price(new BigDecimal(faker.commerce().price()))
                .priceCurrency("USD")
                .imageUrl("example.com/image/" + shortUUID() + ".jpg")
                .build();
    }

    private Context getContext() {
        return Context.builder()
                .pageId("pg-" + shortUUID())
                .position(1L)
                .searchQuery("show me products like...")
                .source(faker.commerce().vendor())
                .referrer("some referrer")
                .build();
    }

    private String shortUUID() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    private String getTimestamp() {
        return LocalDateTime.now().toString();
    }
}
