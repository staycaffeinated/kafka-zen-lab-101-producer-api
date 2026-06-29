package acme.labs.adapters.edge.outbound.kafka;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
class KafkaSendProtocolTest {

    KafkaSendProtocol producerUnderTest;

    @MockitoBean
    KafkaTemplate<String, String> mockKafkaTemplate;

    @BeforeEach
    void setUp() {
        producerUnderTest = new KafkaSendProtocol(mockKafkaTemplate);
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
