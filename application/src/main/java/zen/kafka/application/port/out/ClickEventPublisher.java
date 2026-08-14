package zen.kafka.application.port.out;

import java.util.concurrent.CompletableFuture;
import zen.kafka.domain.events.ClickEvent;

public interface ClickEventPublisher {

    CompletableFuture<Void> publish(ClickEvent event);

    CompletableFuture<Void> publishBatch(Iterable<ClickEvent> events);
}
