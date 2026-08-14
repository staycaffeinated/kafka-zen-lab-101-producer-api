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
public class KafkaClickEventPublisherAdapter implements ClickEventPublisher {

    private final TopicRouter topicRouter;
    private final MessageBrokerPort messageProducer;
    private final JsonMapper jsonMapper;

    public KafkaClickEventPublisherAdapter(
            TopicRouter topicRouter, MessageBrokerPort messageProducer, JsonMapper jsonMapper) {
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
        try {
            messageProducer.send(topic, event.getPartitionKey(), payload).join();
            log.info("Event published to topic: {}", topic);
        } catch (Exception ex) {
            log.error("Failed to publish to topic {}, routing to DLQ: {}", topic, ex.getMessage());
            messageProducer
                    .send(topicRouter.dlqTopic(), event.getPartitionKey(), payload)
                    .join();
            log.warn("Event routed to DLQ: {}", topicRouter.dlqTopic());
        }
    }
}
