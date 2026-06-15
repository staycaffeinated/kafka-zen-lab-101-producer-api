package acme.labs.adapters.edge.outbound.kafka;

import static org.mockito.Mockito.*;

import acme.labs.domain.edge.out.MessageProducer;
import acme.labs.domain.edge.out.TopicRouter;
import acme.labs.domain.events.ProductAddedToCartEvent;
import acme.labs.domain.events.ProductViewedEvent;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import tools.jackson.databind.json.JsonMapper;

@ExtendWith(SpringExtension.class)
class KafkaEventPublisherTest {

    @MockitoBean
    TopicRouter topicRouter;

    @MockitoBean
    MessageProducer messageProducer;

    JsonMapper jsonMapper = JsonMapper.builder().build();

    KafkaEventPublisher publisherUnderTest;

    @BeforeEach
    void setUp() {
        when(topicRouter.route(any())).thenReturn("fake-topic");
        when(messageProducer.send(any(), any(), any())).thenReturn(CompletableFuture.completedFuture(null));

        publisherUnderTest = new KafkaEventPublisher(topicRouter, messageProducer, jsonMapper);
    }

    @Nested
    class ProductViewedEventUseCases {
        @Test
        void shouldPublishProductViewedEvent() {
            var event = getProductViewedEvent();
            publisherUnderTest.publish(event);
            verify(messageProducer, times(1)).send(any(), any(), any());
        }
    }

    @Nested
    class ProductAddedToCartEventUseCases {
        @Test
        void shouldPublishProductAddedToCartEvent() {
            var event = getProductAddedToCartEvent();
            publisherUnderTest.publish(event);
            verify(messageProducer, times(1)).send(any(), any(), any());
        }
    }

    @Nested
    class PublishBatchUseCases {
        @Test
        void shouldPublishBatch() {
            var list = List.of(getProductViewedEvent(), getProductViewedEvent());
            publisherUnderTest.publishBatch(list);
            verify(messageProducer, times(2)).send(any(), any(), any());
        }
    }

    private ProductViewedEvent getProductViewedEvent() {
        return ProductViewedEvent.builder().build();
    }

    private ProductAddedToCartEvent getProductAddedToCartEvent() {
        return ProductAddedToCartEvent.builder().build();
    }
}
