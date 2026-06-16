package acme.labs.application.usecases;

import acme.labs.domain.edge.inbound.ClickEventSupplier;
import acme.labs.domain.edge.inbound.MessageDeliveryUseCase;
import acme.labs.domain.edge.outbound.ClickEventPublisher;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MessageDeliveryService implements MessageDeliveryUseCase {

    private final ClickEventPublisher publisher;
    private final ClickEventSupplier clickEventSupplier;
    private final ScheduledExecutorService scheduler;

    // @Transactional("kafkaTransactionManager")
    public void publishMessages() {
        clickEventSupplier.sampleOfProductAddedToCartEvent(10).forEach(publisher::publish);
        clickEventSupplier.sampleOfProductViewedEvent(10).forEach(publisher::publish);
    }

    public void publishMessagesForNSeconds(int seconds) {
        ScheduledFuture<?> task = scheduler.scheduleAtFixedRate(this::publishMessages, 0, 100, TimeUnit.MILLISECONDS);
        scheduler.schedule(() -> task.cancel(false), seconds, TimeUnit.SECONDS);
    }
}
