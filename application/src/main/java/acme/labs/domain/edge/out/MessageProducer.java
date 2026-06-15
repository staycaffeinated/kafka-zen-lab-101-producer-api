package acme.labs.domain.edge.out;

import java.util.concurrent.CompletableFuture;

public interface MessageProducer {
    CompletableFuture<Void> send(String topic, String key, String value);

    void flush();

    CompletableFuture<Void> close();
}
