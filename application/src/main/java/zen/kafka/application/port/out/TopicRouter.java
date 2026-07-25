package zen.kafka.application.port.out;

public interface TopicRouter {
    String route(String eventType);

    String dlqTopic();
}
