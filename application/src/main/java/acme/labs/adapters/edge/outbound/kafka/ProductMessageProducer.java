package acme.labs.adapters.edge.outbound.kafka;

import acme.labs.domain.edge.out.MessageProducer;
import java.util.concurrent.CompletableFuture;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProductMessageProducer implements MessageProducer {

    private final KafkaTemplate<@NonNull String, @NonNull String> kafkaTemplate;

    @Override
    public CompletableFuture<SendResult<@NonNull String, @NonNull String>> send(
            String topic, String key, String value) {
        return kafkaTemplate.send(topic, key, value);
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
