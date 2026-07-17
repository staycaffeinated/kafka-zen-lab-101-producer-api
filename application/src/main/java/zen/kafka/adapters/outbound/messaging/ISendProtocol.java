package zen.kafka.adapters.outbound.messaging;

import java.util.concurrent.CompletableFuture;

public interface ISendProtocol {
    CompletableFuture<Void> send(String topic, String key, String value);

    void flush();

    CompletableFuture<Void> close();
}
