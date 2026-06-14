package acme.labs.domain.events;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ProductViewedEventTest {

    @Test
    void shouldReturnString() {
        ProductViewedEvent event = ProductViewedEvent.builder().build();
        String result = event.toString();
        assertThat(result).contains("product:");
        assertThat(result).contains("context:");
    }
}
