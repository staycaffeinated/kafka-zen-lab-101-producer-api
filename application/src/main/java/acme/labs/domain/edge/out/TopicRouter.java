package acme.labs.domain.edge.out;

public interface TopicRouter {

    /**
     * Route the event to the appropriate topic
     * @param eventType the kind of event to route
     * @return the topic to which the event should be routed
     */
    String route(String eventType);
}
