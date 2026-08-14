package zen.kafka.adapters.outbound.messaging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.json.JsonMapper;
import zen.kafka.adapters.outbound.messaging.topology.Schema;
import zen.kafka.application.port.out.MessageBrokerPort;
import zen.kafka.application.port.out.TopicRouter;
import zen.kafka.domain.events.ClickEvent;
import zen.kafka.domain.events.ProductAddedToCartEvent;
import zen.kafka.domain.events.ProductViewedEvent;

@ExtendWith(MockitoExtension.class)
class KafkaClickEventPublisherAdapterTest {

    @Mock
    TopicRouter topicRouter;

    @Mock
    MessageBrokerPort messageProducer;

    JsonMapper jsonMapper = JsonMapper.builder().build();

    KafkaClickEventPublisherAdapter publisherUnderTest;

    @BeforeEach
    void setUp() {
        when(topicRouter.route(any())).thenReturn(Schema.Topics.CLICK_EVENT_RECEIVED);
        when(messageProducer.send(any(), any(), any())).thenReturn(CompletableFuture.completedFuture(null));

        publisherUnderTest = new KafkaClickEventPublisherAdapter(topicRouter, messageProducer, jsonMapper);
    }

    @Nested
    class ProductViewedEventUseCases {
        @Test
        void shouldPublishProductViewedEvent() {
            var event = getProductViewedEvent();
            publisherUnderTest.publish(event).join();
            verify(messageProducer, times(1)).send(eq(Schema.Topics.CLICK_EVENT_RECEIVED), any(), any());
        }

        @Test
        void shouldPublishProductViewedEventToCorrectTopic() {
            var topicCaptor = ArgumentCaptor.forClass(String.class);

            publisherUnderTest.publish(getProductViewedEvent()).join();

            verify(messageProducer).send(topicCaptor.capture(), any(), any());
            assertThat(topicCaptor.getValue()).isEqualTo(Schema.Topics.CLICK_EVENT_RECEIVED);
        }
    }

    @Nested
    class ProductAddedToCartEventUseCases {
        @Test
        void shouldPublishProductAddedToCartEvent() {
            var event = getProductAddedToCartEvent();
            publisherUnderTest.publish(event).join();
            verify(messageProducer, times(1)).send(eq(Schema.Topics.CLICK_EVENT_RECEIVED), any(), any());
        }

        @Test
        void shouldPublishProductAddedToCartEventToCorrectTopic() {
            var topicCaptor = ArgumentCaptor.forClass(String.class);

            publisherUnderTest.publish(getProductAddedToCartEvent()).join();

            verify(messageProducer).send(topicCaptor.capture(), any(), any());
            assertThat(topicCaptor.getValue()).isEqualTo(Schema.Topics.CLICK_EVENT_RECEIVED);
        }
    }

    @Nested
    class PublishBatchUseCases {
        @Test
        void shouldPublishBatch() {
            var list = List.of(getProductViewedEvent(), getProductViewedEvent());
            publisherUnderTest.publishBatch(list).join();
            verify(messageProducer, times(2)).send(any(), any(), any());
        }

        @Test
        void shouldPublishBatchToCorrectTopic() {
            var topicCaptor = ArgumentCaptor.forClass(String.class);
            var list = List.of(getProductViewedEvent(), getProductAddedToCartEvent());

            publisherUnderTest.publishBatch(list).join();

            verify(messageProducer, times(2)).send(topicCaptor.capture(), any(), any());
            assertThat(topicCaptor.getAllValues()).hasSize(2).containsOnly(Schema.Topics.CLICK_EVENT_RECEIVED);
        }
    }

    @Nested
    class PublishFailureUseCases {

        @Test
        void shouldRouteToDeadLetterQueue_whenPublishFails() {
            when(topicRouter.dlqTopic()).thenReturn(Schema.Topics.CLICK_EVENT_DLQ);
            when(messageProducer.send(any(), any(), any()))
                    .thenReturn(CompletableFuture.failedFuture(new RuntimeException("Kafka unavailable")))
                    .thenReturn(CompletableFuture.completedFuture(null));

            publisherUnderTest.publish(getProductViewedEvent()).join();

            verify(messageProducer).send(eq(Schema.Topics.CLICK_EVENT_DLQ), any(), any());
        }

        @Test
        void shouldPreservePartitionKey_whenRoutingToDeadLetterQueue() {
            when(topicRouter.dlqTopic()).thenReturn(Schema.Topics.CLICK_EVENT_DLQ);
            var event = getProductViewedEvent();
            when(messageProducer.send(any(), any(), any()))
                    .thenReturn(CompletableFuture.failedFuture(new RuntimeException("Kafka unavailable")))
                    .thenReturn(CompletableFuture.completedFuture(null));
            var keyCaptor = ArgumentCaptor.forClass(String.class);

            publisherUnderTest.publish(event).join();

            verify(messageProducer, times(2)).send(any(), keyCaptor.capture(), any());
            assertThat(keyCaptor.getAllValues()).hasSize(2).containsOnly(event.getPartitionKey());
        }

        @Test
        void shouldNotRouteToDlq_whenPublishSucceeds() {
            publisherUnderTest.publish(getProductViewedEvent()).join();

            verify(messageProducer, never()).send(eq(Schema.Topics.CLICK_EVENT_DLQ), any(), any());
        }

        @Test
        void shouldThrow_whenDlqWriteAlsoFails() {
            when(topicRouter.dlqTopic()).thenReturn(Schema.Topics.CLICK_EVENT_DLQ);
            when(messageProducer.send(any(), any(), any()))
                    .thenReturn(CompletableFuture.failedFuture(new RuntimeException("primary unavailable")))
                    .thenReturn(CompletableFuture.failedFuture(new RuntimeException("dlq unavailable")));

            assertThatThrownBy(() -> publisherUnderTest.publish(getProductViewedEvent()).join())
                    .isInstanceOf(Exception.class);

            verify(messageProducer).send(eq(Schema.Topics.CLICK_EVENT_DLQ), any(), any());
        }
    }

    private ClickEvent getProductViewedEvent() {
        return ProductViewedEvent.builder().build();
    }

    private ClickEvent getProductAddedToCartEvent() {
        return ProductAddedToCartEvent.builder().build();
    }
}
