package acme.labs.adapters.internal.topology;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.CreateTopicsResult;
import org.apache.kafka.common.KafkaFuture;
import org.apache.kafka.common.errors.TopicExistsException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
@SuppressWarnings("unchecked")
class TopicProvisionerTest {

    KafkaAdmin mockKafkaAdmin;
    AdminClient mockAdminClient;
    CreateTopicsResult mockResult;
    TopicProvisioner provisionerUnderTest;

    @BeforeEach
    void setUp() {
        mockKafkaAdmin = mock(KafkaAdmin.class);
        mockAdminClient = mock(AdminClient.class);
        mockResult = mock(CreateTopicsResult.class);
        when(mockKafkaAdmin.getConfigurationProperties()).thenReturn(Map.of());
        when(mockAdminClient.createTopics(any())).thenReturn(mockResult);
        provisionerUnderTest = new TopicProvisioner(mockKafkaAdmin);
    }

    @Nested
    class CreateStandardTopics {

        @Test
        void shouldCompleteNormallyWhenTopicAlreadyExists() {
            var existsFuture = futureCompletedWith(new TopicExistsException("exists"));
            when(mockResult.values()).thenReturn(Map.of(Schema.Topics.CLICK_EVENT_RECEIVED, existsFuture));
            when(mockResult.all()).thenReturn(KafkaFuture.<Void>completedFuture(null));

            try (MockedStatic<AdminClient> staticAdmin = mockStatic(AdminClient.class)) {
                staticAdmin.when(() -> AdminClient.create(any(Map.class))).thenReturn(mockAdminClient);
                assertThatCode(() -> provisionerUnderTest.createStandardTopics())
                        .doesNotThrowAnyException();
            }
        }

        @Test
        void shouldCompleteNormallyWhenTopicCreatedSuccessfully() {
            var successFuture = futureCompletedWith(null);
            when(mockResult.values()).thenReturn(Map.of(Schema.Topics.CLICK_EVENT_RECEIVED, successFuture));
            when(mockResult.all()).thenReturn(KafkaFuture.<Void>completedFuture(null));

            try (MockedStatic<AdminClient> staticAdmin = mockStatic(AdminClient.class)) {
                staticAdmin.when(() -> AdminClient.create(any(Map.class))).thenReturn(mockAdminClient);
                assertThatCode(() -> provisionerUnderTest.createStandardTopics())
                        .doesNotThrowAnyException();
            }
        }

        @Test
        void shouldCompleteNormallyOnUnexpectedTopicCreationFailure() {
            var errorFuture = futureCompletedWith(new RuntimeException("broker error"));
            when(mockResult.values()).thenReturn(Map.of(Schema.Topics.CLICK_EVENT_RECEIVED, errorFuture));
            when(mockResult.all()).thenReturn(KafkaFuture.<Void>completedFuture(null));

            try (MockedStatic<AdminClient> staticAdmin = mockStatic(AdminClient.class)) {
                staticAdmin.when(() -> AdminClient.create(any(Map.class))).thenReturn(mockAdminClient);
                assertThatCode(() -> provisionerUnderTest.createStandardTopics())
                        .doesNotThrowAnyException();
            }
        }

        @Test
        void shouldReInterruptThreadOnInterruptedException() throws Exception {
            var allFuture = allFutureFailingWith(new InterruptedException("interrupted"));
            when(mockResult.values()).thenReturn(Map.of());
            when(mockResult.all()).thenReturn(allFuture);

            try (MockedStatic<AdminClient> staticAdmin = mockStatic(AdminClient.class)) {
                staticAdmin.when(() -> AdminClient.create(any(Map.class))).thenReturn(mockAdminClient);
                try {
                    provisionerUnderTest.createStandardTopics();
                    assertThat(Thread.currentThread().isInterrupted()).isTrue();
                } finally {
                    Thread.interrupted();
                }
            }
        }

        @Test
        void shouldCompleteNormallyOnExecutionException() throws Exception {
            var allFuture = allFutureFailingWith(new ExecutionException("exec", new RuntimeException()));
            when(mockResult.values()).thenReturn(Map.of());
            when(mockResult.all()).thenReturn(allFuture);

            try (MockedStatic<AdminClient> staticAdmin = mockStatic(AdminClient.class)) {
                staticAdmin.when(() -> AdminClient.create(any(Map.class))).thenReturn(mockAdminClient);
                assertThatCode(() -> provisionerUnderTest.createStandardTopics())
                        .doesNotThrowAnyException();
            }
        }

        @Test
        void shouldCompleteNormallyOnTimeoutException() throws Exception {
            var allFuture = allFutureFailingWith(new TimeoutException("timed out"));
            when(mockResult.values()).thenReturn(Map.of());
            when(mockResult.all()).thenReturn(allFuture);

            try (MockedStatic<AdminClient> staticAdmin = mockStatic(AdminClient.class)) {
                staticAdmin.when(() -> AdminClient.create(any(Map.class))).thenReturn(mockAdminClient);
                assertThatCode(() -> provisionerUnderTest.createStandardTopics())
                        .doesNotThrowAnyException();
            }
        }
    }

    @SuppressWarnings("unchecked")
    private KafkaFuture<Void> futureCompletedWith(Throwable ex) {
        var future = (KafkaFuture<Void>) mock(KafkaFuture.class);
        doAnswer(inv -> {
                    KafkaFuture.BiConsumer<Void, Throwable> handler = inv.getArgument(0);
                    handler.accept(null, ex);
                    return future;
                })
                .when(future)
                .whenComplete(any());
        return future;
    }

    @SuppressWarnings("unchecked")
    private KafkaFuture<Void> allFutureFailingWith(Exception ex) throws Exception {
        var future = (KafkaFuture<Void>) mock(KafkaFuture.class);
        when(future.get(10L, TimeUnit.SECONDS)).thenThrow(ex);
        return future;
    }
}
