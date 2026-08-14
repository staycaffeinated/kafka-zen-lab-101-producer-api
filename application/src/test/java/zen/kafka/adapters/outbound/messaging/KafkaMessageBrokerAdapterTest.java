package zen.kafka.adapters.outbound.messaging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

@ExtendWith(MockitoExtension.class)
class KafkaMessageBrokerAdapterTest {

    KafkaMessageBrokerAdapter producerUnderTest;

    @Mock
    KafkaTemplate<String, String> mockKafkaTemplate;

    @BeforeEach
    void setUp() {
        producerUnderTest = new KafkaMessageBrokerAdapter(mockKafkaTemplate);
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldSendMessage() {
        var mockSendResult = mock(org.springframework.kafka.support.SendResult.class);
        var mockMetadata = mock(org.apache.kafka.clients.producer.RecordMetadata.class);
        when(mockSendResult.getRecordMetadata()).thenReturn(mockMetadata);
        when(mockMetadata.partition()).thenReturn(0);
        when(mockMetadata.offset()).thenReturn(0L);
        when(mockKafkaTemplate.send(any(), any(), any())).thenReturn(CompletableFuture.completedFuture(mockSendResult));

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
