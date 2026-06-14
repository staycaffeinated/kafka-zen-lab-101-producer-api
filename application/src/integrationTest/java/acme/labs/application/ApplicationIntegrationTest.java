/*
 * Copyright 2026 [CopyrightOwner]
 */
package acme.labs.application;

import static org.assertj.core.api.Assertions.assertThat;

import acme.labs.common.persistence.RegisterDatabaseProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.ComponentScan;

@SpringBootTest
@ComponentScan(basePackages = "acme.labs")
class ApplicationIntegrationTest implements RegisterDatabaseProperties {

    @Autowired
    ApplicationContext context;

    @Test
    void contextLoads() {
        assertThat(context).isNotNull();
    }
}
