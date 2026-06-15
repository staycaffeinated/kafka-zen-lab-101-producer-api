package acme.labs.adapters.edge.outbound.kafka;

import acme.labs.domain.edge.out.MessageProducer;
import java.util.concurrent.CompletableFuture;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductMessageProducer implements MessageProducer {

    private final KafkaTemplate<@NonNull String, @NonNull String> kafkaTemplate;

    @Override
    public CompletableFuture<Void> send(String topic, String key, String value) {
        return kafkaTemplate
                .send(topic, key, value)
                .thenAccept(result -> log.debug(
                        "Sent to {} partition {} offset {}",
                        topic,
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset()));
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
