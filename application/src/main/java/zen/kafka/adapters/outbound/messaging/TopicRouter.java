package zen.kafka.adapters.outbound.messaging;

public interface TopicRouter {
    String route(String eventType);

    String dlqTopic();
}
