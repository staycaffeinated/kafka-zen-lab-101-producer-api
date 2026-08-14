package zen.kafka.adapters.outbound.messaging;

import java.util.concurrent.CompletableFuture;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import zen.kafka.application.port.out.MessageBrokerPort;

@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaMessageBrokerAdapter implements MessageBrokerPort {

    private final KafkaTemplate<@NonNull String, @NonNull String> kafkaTemplate;

    @Override
    public CompletableFuture<Void> send(String topic, String key, String value) {
        log.debug("===> Sending message to topic {} with key {} and value {}", topic, key, value);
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
        kafkaTemplate.flush();
        return CompletableFuture.completedFuture(null);
    }
}
