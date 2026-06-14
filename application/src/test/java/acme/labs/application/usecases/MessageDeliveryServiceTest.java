package acme.labs.application.usecases;

import static org.mockito.Mockito.*;

import acme.labs.adapters.edge.inbound.suppliers.ProductClickEventSupplier;
import acme.labs.adapters.edge.outbound.kafka.KafkaEventPublisher;
import acme.labs.domain.edge.in.ClickEventSupplier;
import acme.labs.domain.events.ProductAddedToCartEvent;
import acme.labs.domain.events.ProductViewedEvent;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
class MessageDeliveryServiceTest {

    MessageDeliveryService serviceUnderTest;

    @MockitoBean
    KafkaEventPublisher mockPublisher;

    ClickEventSupplier supplier = new ProductClickEventSupplier();

    @MockitoBean
    ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    @BeforeEach
    void setUp() {
        serviceUnderTest = new MessageDeliveryService(mockPublisher, supplier, scheduler);
    }

    @Test
    void shouldPublishMessages() {
        serviceUnderTest.publishMessages();
        verify(mockPublisher, times(10)).publish(any(ProductAddedToCartEvent.class));
        verify(mockPublisher, times(10)).publish(any(ProductViewedEvent.class));
    }

    @Test
    void shouldPublishMessagesForNSeconds() {
        serviceUnderTest.publishMessagesForNSeconds(10);
        verify(scheduler, times(1)).scheduleAtFixedRate(any(), anyLong(), anyLong(), any());
    }
}
