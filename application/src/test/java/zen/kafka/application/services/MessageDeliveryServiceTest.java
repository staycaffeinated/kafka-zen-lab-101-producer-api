package zen.kafka.application.services;

import static org.mockito.Mockito.*;

import java.util.concurrent.Callable;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import zen.kafka.adapters.inbound.suppliers.ProductClickEventSupplier;
import zen.kafka.application.port.in.EventSampleFactory;
import zen.kafka.application.port.out.ClickEventPublisher;
import zen.kafka.domain.events.ProductAddedToCartEvent;
import zen.kafka.domain.events.ProductViewedEvent;

@ExtendWith(MockitoExtension.class)
class MessageDeliveryServiceTest {

    MessageDeliveryService serviceUnderTest;

    @Mock
    ClickEventPublisher mockPublisher;

    EventSampleFactory supplier = new ProductClickEventSupplier();

    @Mock
    ScheduledExecutorService scheduler;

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
        verify(scheduler, times(1)).schedule(any(Callable.class), eq(10L), eq(TimeUnit.SECONDS));
    }
}
