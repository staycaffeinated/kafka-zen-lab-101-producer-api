package acme.labs.domain.edge.out;

import java.util.concurrent.CompletableFuture;
import org.jspecify.annotations.NonNull;
import org.springframework.kafka.support.SendResult;

public interface MessageProducer {
    CompletableFuture<SendResult<@NonNull String, @NonNull String>> send(String topic, String key, String value);

    void flush();

    CompletableFuture<Void> close();
}
