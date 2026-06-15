/*
 * Copyright 2026 [CopyrightOwner]
 */

package acme.labs.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;

/**
 * Kafka admin configuration. Topics are provisioned via TopicProvisioner.
 * KafkaAdmin bean is auto-configured by Spring Boot from spring.kafka.* properties.
 */
@Configuration
@EnableKafka
public class KafkaAdminConfiguration {}
