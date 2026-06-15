package acme.labs.adapters.test;

import acme.labs.domain.events.ClickEvent;
import acme.labs.domain.events.ProductAddedToCartEvent;
import acme.labs.domain.events.ProductViewedEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class InMemoryEventPublisherImpl implements InMemoryEventPublisher {

    private final List<ClickEvent> published = new ArrayList<>();

    @Override
    public void publish(ProductViewedEvent event) {
        published.add(event);
    }

    @Override
    public void publish(ProductAddedToCartEvent event) {
        published.add(event);
    }

    @Override
    public void publishBatch(Iterable<ProductViewedEvent> events) {
        events.forEach(published::add);
    }

    public List<ClickEvent> getPublished() {
        return Collections.unmodifiableList(published);
    }

    public void clear() {
        published.clear();
    }
}
