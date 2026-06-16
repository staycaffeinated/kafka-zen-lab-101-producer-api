package acme.labs.adapters.edge.outbound.kafka;

import acme.labs.adapters.internal.topology.Schema;
import acme.labs.domain.edge.outbound.TopicRouter;
import org.springframework.stereotype.Component;

@Component
public class StaticTopicRouter implements TopicRouter {
    @Override
    public String route(String eventType) {
        return Schema.Topics.CLICK_EVENT_RECEIVED;
    }

    @Override
    public String dlqTopic() {
        return Schema.Topics.CLICK_EVENT_DLQ;
    }
}
