package zen.kafka.application.services;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import zen.kafka.application.port.in.EventSampleFactory;
import zen.kafka.application.port.in.MessageDeliveryUseCase;
import zen.kafka.application.port.out.ClickEventPublisher;

@Service
@RequiredArgsConstructor
public class MessageDeliveryService implements MessageDeliveryUseCase {

    private final ClickEventPublisher publisher;
    private final EventSampleFactory clickEventSupplier;
    private final ScheduledExecutorService scheduler;

    public void publishMessages() {
        clickEventSupplier.sampleOfProductAddedToCartEvent(10).forEach(publisher::publish);
        clickEventSupplier.sampleOfProductViewedEvent(10).forEach(publisher::publish);
    }

    public void publishMessagesForNSeconds(int seconds) {
        ScheduledFuture<?> task = scheduler.scheduleAtFixedRate(this::publishMessages, 0, 1, TimeUnit.SECONDS);
        scheduler.schedule(() -> task.cancel(false), seconds, TimeUnit.SECONDS);
    }
}
