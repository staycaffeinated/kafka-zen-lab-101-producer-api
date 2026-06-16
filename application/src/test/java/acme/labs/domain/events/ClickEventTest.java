package acme.labs.domain.events;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ClickEventTest {

    @Test
    void shouldBuildString() {
        ClickEvent event = ProductViewedEventTest.getProductViewedEvent();
        String result = event.toString();
        assertThat(result).contains("eventId=");
    }
}
