package zen.kafka.adapters.outbound.messaging;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.StreamSupport;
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
    public CompletableFuture<Void> publish(ClickEvent event) {
        return doPublish(event);
    }

    @Override
    public CompletableFuture<Void> publishBatch(Iterable<ClickEvent> events) {
        List<CompletableFuture<Void>> futures =
                StreamSupport.stream(events.spliterator(), false).map(this::doPublish).toList();
        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));
    }

    private CompletableFuture<Void> doPublish(ClickEvent event) {
        String topic = topicRouter.route(event.getEventType());
        String payload = jsonMapper.writeValueAsString(event);
        return messageProducer
                .send(topic, event.getPartitionKey(), payload)
                .thenRun(() -> log.info("Event published to topic: {}", topic))
                .exceptionallyCompose(primaryEx -> {
                    log.error(
                            "Failed to publish to topic={}, routing to DLQ. Cause: {}",
                            topic,
                            primaryEx.getMessage());
                    return messageProducer
                            .send(topicRouter.dlqTopic(), event.getPartitionKey(), payload)
                            .thenRun(() -> log.warn("Event routed to DLQ: {}", topicRouter.dlqTopic()))
                            .whenComplete((v, dlqEx) -> {
                                if (dlqEx != null) {
                                    dlqEx.addSuppressed(primaryEx);
                                    log.error(
                                            "DLQ write also failed for topic={} — event lost",
                                            topic,
                                            dlqEx);
                                }
                            });
                });
    }
}
