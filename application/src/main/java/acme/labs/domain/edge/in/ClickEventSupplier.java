package acme.labs.domain.edge.in;

import acme.labs.domain.events.ProductAddedToCartEvent;
import acme.labs.domain.events.ProductViewedEvent;

public interface ClickEventSupplier {
    ProductAddedToCartEvent productAddedToCartEvent();

    ProductViewedEvent productViewedEvent();

    Iterable<ProductViewedEvent> sampleOfProductViewedEvent(int count);

    Iterable<ProductAddedToCartEvent> sampleOfProductAddedToCartEvent(int count);
}
