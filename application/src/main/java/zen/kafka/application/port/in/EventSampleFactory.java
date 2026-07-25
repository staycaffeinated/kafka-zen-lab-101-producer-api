package zen.kafka.application.port.in;

import java.util.List;
import zen.kafka.domain.events.ClickEvent;

public interface EventSampleFactory {
    ClickEvent productAddedToCartEvent();

    ClickEvent productViewedEvent();

    List<? extends ClickEvent> sampleOfProductViewedEvent(int count);

    List<? extends ClickEvent> sampleOfProductAddedToCartEvent(int count);
}
