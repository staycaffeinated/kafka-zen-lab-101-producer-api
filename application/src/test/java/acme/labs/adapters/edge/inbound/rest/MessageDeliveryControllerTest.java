package acme.labs.adapters.edge.inbound.rest;

import static org.assertj.core.api.Assertions.assertThat;

import acme.labs.application.usecases.MessageDeliveryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
class MessageDeliveryControllerTest {

    MessageDeliveryController controllerUnderTest;

    @MockitoBean
    MessageDeliveryService mockDeliveryService;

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

    @Nested
    class PublishForNSecondsUseCases {
        @ParameterizedTest
        @ValueSource(ints = {0, -1})
        void whenInvalidTime_expectBadRequest(int time) {
            var response = controllerUnderTest.publishForNSeconds(time);
            assertThat(response.getStatusCode().is4xxClientError()).isTrue();
        }

        @Test
        void whenValidTime_expectOk() {
            var response = controllerUnderTest.publishForNSeconds(50);
            assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        }
    }
}
