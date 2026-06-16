package acme.labs.domain.edge.inbound;

import acme.labs.domain.events.ProductAddedToCartEvent;
import acme.labs.domain.events.ProductViewedEvent;
import java.util.List;

public interface ClickEventSupplier {
    ProductAddedToCartEvent productAddedToCartEvent();

    ProductViewedEvent productViewedEvent();

    List<ProductViewedEvent> sampleOfProductViewedEvent(int count);

    List<ProductAddedToCartEvent> sampleOfProductAddedToCartEvent(int count);
}
