package acme.labs.adapters.edge.outbound.kafka;

import acme.labs.adapters.internal.topology.Schema;
import acme.labs.domain.edge.outbound.ClickEventPublisher;
import acme.labs.domain.edge.outbound.IMessageTransmitter;
import acme.labs.domain.edge.outbound.TopicRouter;
import acme.labs.domain.events.ClickEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Component
public class KafkaEventPublisher implements ClickEventPublisher {

    private final TopicRouter topicRouter;
    private final IMessageTransmitter messageProducer;
    private final JsonMapper jsonMapper;

    public KafkaEventPublisher(TopicRouter topicRouter, IMessageTransmitter messageProducer, JsonMapper jsonMapper) {
        this.topicRouter = topicRouter;
        this.messageProducer = messageProducer;
        this.jsonMapper = jsonMapper;
    }

    @Override
    public void publish(ClickEvent event) {
        doPublish(event);
    }

    @Override
    public void publishBatch(Iterable<ClickEvent> events) {
        events.forEach(this::publish);
    }

    private void doPublish(ClickEvent event) {
        String topic = topicRouter.route(event.getEventType());
        messageProducer
                .send(topic, event.getPartitionKey(), jsonMapper.writeValueAsString(event))
                .thenAccept(v -> log.info("Event published to topic: {}", topic))
                .exceptionally(ex -> {
                    log.error("Failed to publish event to topic {}: {}", topic, ex.getMessage(), ex);
                    messageProducer.send(
                            Schema.Topics.CLICK_EVENT_DLQ,
                            event.getPartitionKey(),
                            jsonMapper.writeValueAsString(event));
                    return null;
                });
    }
}
