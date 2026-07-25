package zen.kafka.adapters.inbound.rest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import zen.kafka.application.port.in.MessageDeliveryUseCase;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class MessageDeliveryControllerTest {

    MessageDeliveryController controllerUnderTest;

    @Mock
    MessageDeliveryUseCase mockDeliveryService;

    @BeforeEach
    void setUp() {
        controllerUnderTest = new MessageDeliveryController(mockDeliveryService);
    }

    @Nested
    class PublishUseCases {
        @Test
        void shouldRespond() {
            var response = controllerUnderTest.publish();
            assertThat(response).isNotNull();
        }
    }

}
