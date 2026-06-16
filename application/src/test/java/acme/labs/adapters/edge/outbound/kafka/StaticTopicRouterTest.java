package acme.labs.adapters.edge.outbound.kafka;

import static org.assertj.core.api.Assertions.assertThat;

import acme.labs.adapters.internal.topology.Schema;
import org.junit.jupiter.api.Test;

class StaticTopicRouterTest {

    StaticTopicRouter router = new StaticTopicRouter();

    @Test
    void shouldReturnTopic() {
        String topic = router.route("test");
        assertThat(topic).isEqualTo(Schema.Topics.CLICK_EVENT_RECEIVED);
    }

    @Test
    void shouldReturnDlqTopic() {
        assertThat(router.dlqTopic()).isEqualTo(Schema.Topics.CLICK_EVENT_DLQ);
    }
}
