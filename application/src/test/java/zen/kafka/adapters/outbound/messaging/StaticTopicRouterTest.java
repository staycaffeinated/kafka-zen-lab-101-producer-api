package zen.kafka.adapters.outbound.messaging;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import zen.kafka.adapters.outbound.messaging.topology.Schema;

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
