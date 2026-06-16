package acme.labs.domain.edge.outbound;

import acme.labs.domain.events.ClickEvent;

public interface ClickEventPublisher {

    void publish(ClickEvent event);

    void publishBatch(Iterable<ClickEvent> events);
}
