/*
 * Copyright 2026 [CopyrightOwner]
 */

package acme.labs.infrastructure.config;

import acme.labs.infrastructure.api.providers.ResourceIdSupplier;
import acme.labs.infrastructure.utils.ResourceIdGenerator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configure application dependencies
 */
@Configuration
public class ResourceIdSupplierConfiguration {

    @Bean
    public ResourceIdSupplier resourceIdSupplier() {
        return new ResourceIdGenerator();
    }
}
