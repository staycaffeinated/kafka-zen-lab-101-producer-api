package acme.labs.adapters.edge.outbound.kafka;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.concurrent.CompletableFuture;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
class ProductMessageProducerTest {

    ProductMessageProducer producerUnderTest;

    @MockitoBean
    KafkaTemplate<@NotNull String, @NotNull String> mockKafkaTemplate;

    @BeforeEach
    void setUp() {
        when(mockKafkaTemplate.send(any(), any(), any())).thenReturn(CompletableFuture.completedFuture(null));
        producerUnderTest = new ProductMessageProducer(mockKafkaTemplate);
    }

    @Test
    void shouldSendMessage() {
        var response = producerUnderTest.send("some-topic", "some-key", "some-value");
        assertThat(response).isNotNull();
    }

    @Test
    void shouldFlush() {
        producerUnderTest.flush();
        verify(mockKafkaTemplate, times(1)).flush();
    }

    @Test
    void shouldClose() {
        var response = producerUnderTest.close();
        assertThat(response).isNotNull();
    }
}
