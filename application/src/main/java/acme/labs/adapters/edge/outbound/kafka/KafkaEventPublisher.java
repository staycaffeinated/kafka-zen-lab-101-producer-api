package acme.labs.adapters.edge.outbound.kafka;

import acme.labs.domain.edge.out.ProductEventPublisher;
import acme.labs.domain.edge.out.TopicRouter;
import acme.labs.domain.events.ClickEvent;
import acme.labs.domain.events.ProductAddedToCartEvent;
import acme.labs.domain.events.ProductViewedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Component
public class KafkaEventPublisher implements ProductEventPublisher {

    private final TopicRouter topicRouter;
    private final ProductMessageProducer messageProducer;
    private final JsonMapper jsonMapper;

    public KafkaEventPublisher(TopicRouter topicRouter, ProductMessageProducer messageProducer, JsonMapper jsonMapper) {
        this.topicRouter = topicRouter;
        this.messageProducer = messageProducer;
        this.jsonMapper = jsonMapper;
    }

    @Override
    public void publish(ProductViewedEvent event) {
        doPublish(event);
    }

    @Override
    public void publish(ProductAddedToCartEvent event) {
        doPublish(event);
    }

    @Override
    public void publishBatch(Iterable<ProductViewedEvent> events) {
        events.forEach(this::publish);
    }

    private void doPublish(ClickEvent event) {
        String topic = topicRouter.route(event.getEventType());
        messageProducer
                .send(topic, event.getPartitionKey(), jsonMapper.writeValueAsString(event))
                .thenAccept(result -> log.info(
                        "Event published to topic: {} with offset: {}",
                        topic,
                        result.getRecordMetadata().offset()));
    }
}
