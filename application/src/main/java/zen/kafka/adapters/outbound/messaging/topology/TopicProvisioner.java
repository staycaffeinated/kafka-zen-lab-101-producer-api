package zen.kafka.adapters.outbound.messaging.topology;

import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.CreateTopicsResult;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.errors.TopicExistsException;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.stereotype.Component;

/*
 * This is a convenience class that creates the standard topics used by the application.
 * Auto-creating topics and state stores is usually acceptable for local development.
 * Production environments usually have Kubernetes, Terraform or an equivalent tool
 * to create the topics.
 */

@Component
@Slf4j
@RequiredArgsConstructor
public class TopicProvisioner {

    private final KafkaAdmin kafkaAdmin;

    @PostConstruct
    public void createStandardTopics() {
        try (AdminClient client = AdminClient.create(kafkaAdmin.getConfigurationProperties())) {
            List<NewTopic> standardTopics = Schema.allTopics().stream()
                    .map(topic -> new NewTopic(topic, 4, (short) 1))
                    .toList();

            CreateTopicsResult result = client.createTopics(standardTopics);
            result.values()
                    .forEach((topicName, future) -> future.whenComplete((v, ex) -> {
                        if (ex instanceof TopicExistsException) {
                            log.debug("Topic already exists: {}", topicName);
                        } else if (ex != null) {
                            log.error("Failed to create topic {}: {}", topicName, ex.getMessage());
                        } else {
                            log.info("Topic created: {}", topicName);
                        }
                    }));
            result.all().get(10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            log.warn("Topic provisioning was interrupted: {}", e.getMessage());
            Thread.currentThread().interrupt();
        } catch (ExecutionException | TimeoutException e) {
            log.warn("Topic provisioning did not complete: {}", e.getMessage());
        }
    }
}
