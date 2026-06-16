package acme.labs.domain.edge.outbound;

public interface TopicRouter {
    String route(String eventType);

    String dlqTopic();
}
