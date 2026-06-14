package acme.labs.adapters.edge.outbound.kafka;

import acme.labs.domain.edge.out.ProductEventPublisher;
import acme.labs.domain.edge.out.TopicRouter;
import acme.labs.domain.events.ProductAddedToCartEvent;
import acme.labs.domain.events.ProductViewedEvent;
import java.util.concurrent.CompletableFuture;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.support.SendResult;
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
        String topic = topicRouter.route(event.getEventType());
        CompletableFuture<SendResult<String, String>> future =
                messageProducer.send(topic, event.getPartitionKey(), jsonMapper.writeValueAsString(event));
        future.thenAccept(result ->
                log.info("Event published to topic: {} with offset: {}", topic, result.getRecordMetadata().offset()));
    }

    public void publish(ProductAddedToCartEvent event) {
        String topic = topicRouter.route(event.getEventType());
        CompletableFuture<SendResult<String, String>> future =
                messageProducer.send(topic, event.getPartitionKey(), jsonMapper.writeValueAsString(event));
        future.thenAccept(result ->
                log.info("Event published to topic: {} with offset: {}", topic, result.getRecordMetadata().offset()));
    }

    @Override
    public void publishBatch(Iterable<ProductViewedEvent> events) {
        messageProducer.sendBatch(events);
    }
}
