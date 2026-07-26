package zen.kafka.application.port.in;

import java.util.List;
import zen.kafka.domain.events.ClickEvent;

public interface ClickEventSupplier {
    ClickEvent productAddedToCartEvent();

    ClickEvent productViewedEvent();

    List<ClickEvent> sampleOfProductViewedEvent(int count);

    List<ClickEvent> sampleOfProductAddedToCartEvent(int count);
}
