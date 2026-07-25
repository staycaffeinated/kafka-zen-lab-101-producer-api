package zen.kafka.application.port.out;

import java.util.concurrent.CompletableFuture;

public interface MessageBrokerPort {
    CompletableFuture<Void> send(String topic, String key, String value);

    void flush();

    CompletableFuture<Void> close();
}
