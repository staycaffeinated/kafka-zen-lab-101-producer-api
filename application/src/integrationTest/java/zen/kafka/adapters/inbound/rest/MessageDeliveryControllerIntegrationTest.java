package zen.kafka.adapters.inbound.rest;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import tools.jackson.databind.json.JsonMapper;
import zen.kafka.application.port.in.MessageDeliveryUseCase;
import zen.kafka.infrastructure.advice.GlobalExceptionHandler;

@WebMvcTest(MessageDeliveryController.class)
@AutoConfigureMockMvc
@ContextConfiguration(
        classes = {
            MessageDeliveryController.class,
            GlobalExceptionHandler.class,
            MessageDeliveryControllerIntegrationTest.TestConfig.class
        })
@TestPropertySource(properties = "spring.kafka.streams.auto-startup=false")
class MessageDeliveryControllerIntegrationTest {

    @TestConfiguration
    static class TestConfig {
        @Bean
        JsonMapper jsonMapper() {
            return JsonMapper.builder().build();
        }
    }

    @Autowired
    MockMvcTester mockMvcTest;

    @MockitoBean
    MessageDeliveryUseCase messageDeliveryUseCase;

    @Nested
    class PublishUseCases {
        @Test
        void shouldReturnOk() {
            submitPublishRequest().assertThat().hasStatusOk();
        }
    }

    @Nested
    class PublishForNSecondsUseCases {
        @Test
        void shouldPublishForNSeconds() {
            submitPublishForNSecondsRequest(10).assertThat().hasStatusOk();
        }

        @Test
        void shouldRejectNegativeValue() {
            submitPublishForNSecondsRequest(-1).assertThat().hasStatus4xxClientError();
        }
    }

    // --
    // HELPER METHODS
    // --

    protected MvcTestResult submitPublishRequest() {
        return mockMvcTest
                .post()
                .uri("/publish")
                .accept(MediaType.APPLICATION_JSON, MediaType.APPLICATION_PROBLEM_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .exchange();
    }

    protected MvcTestResult submitPublishForNSecondsRequest(int seconds) {
        return mockMvcTest
                .post()
                .uri("/publish/for-seconds/{seconds}", seconds)
                .accept(MediaType.APPLICATION_JSON, MediaType.APPLICATION_PROBLEM_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .exchange();
    }
}
