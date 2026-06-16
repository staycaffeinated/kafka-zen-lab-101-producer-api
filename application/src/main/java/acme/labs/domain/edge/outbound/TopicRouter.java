package acme.labs.domain.edge.out;

public interface TopicRouter {
    String route(String eventType);
}
