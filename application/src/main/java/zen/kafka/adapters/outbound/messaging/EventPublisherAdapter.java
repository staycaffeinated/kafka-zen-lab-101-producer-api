package zen.kafka.adapters.outbound.messaging;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;
import zen.kafka.application.port.out.ClickEventPublisher;
import zen.kafka.application.port.out.MessageBrokerPort;
import zen.kafka.application.port.out.TopicRouter;
import zen.kafka.domain.events.ClickEvent;

@Slf4j
@Component
public class EventPublisherAdapter implements ClickEventPublisher {

    private final TopicRouter topicRouter;
    private final MessageBrokerPort messageProducer;
    private final JsonMapper jsonMapper;

    public EventPublisherAdapter(TopicRouter topicRouter, MessageBrokerPort messageProducer, JsonMapper jsonMapper) {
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
        String payload = jsonMapper.writeValueAsString(event);
        messageProducer
                .send(topic, event.getPartitionKey(), payload)
                .thenAccept(v -> log.info("Event published to topic: {}", topic))
                .exceptionally(ex -> {
                    log.error("Failed to publish event to topic {}: {}", topic, ex.getMessage(), ex);
                    messageProducer
                            .send(topicRouter.dlqTopic(), event.getPartitionKey(), payload)
                            .whenComplete((v, dlqEx) -> {
                                if (dlqEx != null) {
                                    log.error(
                                            "CRITICAL: DLQ write failed for event {}: {}",
                                            event.getPartitionKey(),
                                            dlqEx.getMessage(),
                                            dlqEx);
                                }
                            });
                    return null;
                });
    }
}
