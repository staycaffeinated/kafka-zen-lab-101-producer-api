package acme.labs.application.usecases;

import acme.labs.adapters.edge.out.kafka.KafkaEventPublisher;
import acme.labs.domain.edge.in.ClickEventSupplier;
import acme.labs.domain.edge.in.MessageDeliveryUseCase;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MessageDeliveryService implements MessageDeliveryUseCase {

    private final KafkaEventPublisher publisher;
    private final ClickEventSupplier clickEventSupplier;

    public void publishMessages() {
        Instant start = Instant.now();
        Duration limit = Duration.ofSeconds(30);

        while (Duration.between(start, Instant.now()).compareTo(limit) < 0) {
            var iter = clickEventSupplier.sampleOfProductAddedToCartEvent(10);
            iter.forEach(publisher::publish);
            var iter2 = clickEventSupplier.sampleOfProductViewedEvent(10);
            iter2.forEach(publisher::publish);
            try {
                TimeUnit.MILLISECONDS.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
