package zen.kafka.domain.edge.inbound;

import java.util.List;
import zen.kafka.domain.events.ProductAddedToCartEvent;
import zen.kafka.domain.events.ProductViewedEvent;

public interface ClickEventSupplier {
    ProductAddedToCartEvent productAddedToCartEvent();

    ProductViewedEvent productViewedEvent();

    List<ProductViewedEvent> sampleOfProductViewedEvent(int count);

    List<ProductAddedToCartEvent> sampleOfProductAddedToCartEvent(int count);
}
