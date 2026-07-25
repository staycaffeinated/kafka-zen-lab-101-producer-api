package zen.kafka.application.port.out;

import zen.kafka.domain.events.ClickEvent;

public interface ClickEventPublisher {

    void publish(ClickEvent event);

    void publishBatch(Iterable<ClickEvent> events);
}
