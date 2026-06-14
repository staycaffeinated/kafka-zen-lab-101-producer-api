package acme.labs.application.usecases;

import acme.labs.adapters.edge.outbound.kafka.KafkaEventPublisher;
import acme.labs.domain.edge.in.ClickEventSupplier;
import acme.labs.domain.edge.in.MessageDeliveryUseCase;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MessageDeliveryService implements MessageDeliveryUseCase {

    private final KafkaEventPublisher publisher;
    private final ClickEventSupplier clickEventSupplier;
    private final ScheduledExecutorService scheduler;

    public void publishMessages() {
        clickEventSupplier.sampleOfProductAddedToCartEvent(10).forEach(publisher::publish);
        clickEventSupplier.sampleOfProductViewedEvent(10).forEach(publisher::publish);
    }

    public void publishMessagesForNSeconds(int seconds) {
        ScheduledFuture<?> task = scheduler.scheduleAtFixedRate(
            this::publishMessages, 0, 100, TimeUnit.MILLISECONDS);
        scheduler.schedule(() -> task.cancel(false), seconds, TimeUnit.SECONDS);
    }
}
