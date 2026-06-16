package acme.labs.domain.edge.outbound;

import acme.labs.domain.events.ProductAddedToCartEvent;
import acme.labs.domain.events.ProductViewedEvent;

public interface ProductEventPublisher {

    void publish(ProductViewedEvent event);

    void publish(ProductAddedToCartEvent event);

    void publishBatch(Iterable<ProductViewedEvent> events);
}
