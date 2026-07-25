package zen.kafka.adapters.outbound.messaging;

import org.springframework.stereotype.Component;
import zen.kafka.adapters.outbound.messaging.topology.Schema;
import zen.kafka.application.port.out.TopicRouter;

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
