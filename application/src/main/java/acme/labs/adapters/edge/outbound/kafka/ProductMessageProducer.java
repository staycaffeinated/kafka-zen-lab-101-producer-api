package acme.labs.adapters.edge.outbound.kafka;

import acme.labs.domain.edge.out.MessageProducer;
import acme.labs.domain.events.ProductViewedEvent;
import java.util.concurrent.CompletableFuture;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProductMessageProducer implements MessageProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;

    @Override
    public CompletableFuture<SendResult<String, String>> send(String topic, String key, String value) {
        return kafkaTemplate.send(topic, key, value);
    }

    public void sendBatch(Iterable<ProductViewedEvent> events) {
        kafkaTemplate.executeInTransaction(ops -> {
            for (ProductViewedEvent event : events) {
                ops.send(event.getEventType(), event.getEventId(), event.toString());
            }
            return null;
        });
    }

    @Override
    public void flush() {
        kafkaTemplate.flush();
    }

    @Override
    public CompletableFuture<Void> close() {
        return CompletableFuture.completedFuture(null);
    }
}
