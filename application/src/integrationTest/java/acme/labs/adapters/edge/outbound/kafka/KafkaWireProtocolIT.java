/*
 * Copyright 2026 [CopyrightOwner]
 */
package acme.labs.adapters.edge.outbound.kafka;

import static org.assertj.core.api.Assertions.assertThat;

import acme.labs.adapters.internal.topology.Schema;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Map;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@EmbeddedKafka(
        partitions = 1,
        topics = {Schema.Topics.CLICK_EVENT_RECEIVED, Schema.Topics.CLICK_EVENT_DLQ})
@TestPropertySource(
        properties = {
            "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}",
            "spring.kafka.producer.bootstrap-servers=${spring.embedded.kafka.brokers}"
        })
class KafkaWireProtocolIT {

    private static final Duration CONSUMER_TIMEOUT = Duration.ofSeconds(5);

    @Autowired
    KafkaWireProtocol producerUnderTest;

    @Autowired
    EmbeddedKafkaBroker broker;

    Consumer<String, String> consumer;

    @BeforeEach
    void setUp() {
        var props = Map.<String, Object>of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,
                broker.getBrokersAsString(),
                ConsumerConfig.GROUP_ID_CONFIG,
                "wire-protocol-test-group",
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG,
                "latest",
                ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG,
                "true",
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class,
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class);
        consumer = new DefaultKafkaConsumerFactory<@NotNull String, @NotNull String>(props).createConsumer();
        broker.consumeFromAnEmbeddedTopic(consumer, Schema.Topics.CLICK_EVENT_RECEIVED);
        var assignment = consumer.assignment();
        consumer.seekToEnd(assignment);
        assignment.forEach(tp -> consumer.position(tp));
    }

    @AfterEach
    void tearDown() {
        consumer.close();
    }

    @Nested
    class SendUseCases {

        @Test
        void shouldDeliverMessageToCorrectTopic() {
            producerUnderTest
                    .send(Schema.Topics.CLICK_EVENT_RECEIVED, "test-key", "test-payload")
                    .join();
            producerUnderTest.flush();

            var records = pollRecords();

            assertThat(records).hasSize(1);
            assertThat(records.getFirst().topic()).isEqualTo(Schema.Topics.CLICK_EVENT_RECEIVED);
            assertThat(records.getFirst().key()).isEqualTo("test-key");
            assertThat(records.getFirst().value()).isEqualTo("test-payload");
        }

        @Test
        void shouldPreservePartitionKey() {
            producerUnderTest
                    .send(Schema.Topics.CLICK_EVENT_RECEIVED, "partition-key-abc", "payload")
                    .join();
            producerUnderTest.flush();

            var records = pollRecords();

            assertThat(records).hasSize(1);
            assertThat(records.getFirst().key()).isEqualTo("partition-key-abc");
        }
    }

    private ArrayList<ConsumerRecord<String, String>> pollRecords() {
        var polled = consumer.poll(CONSUMER_TIMEOUT);
        var result = new ArrayList<ConsumerRecord<String, String>>();
        polled.records(Schema.Topics.CLICK_EVENT_RECEIVED).forEach(result::add);
        return result;
    }
}
