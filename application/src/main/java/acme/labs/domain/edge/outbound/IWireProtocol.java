package acme.labs.domain.edge.outbound;

import java.util.concurrent.CompletableFuture;

public interface IMessageTransmitter {
    CompletableFuture<Void> send(String topic, String key, String value);

    void flush();

    CompletableFuture<Void> close();
}
