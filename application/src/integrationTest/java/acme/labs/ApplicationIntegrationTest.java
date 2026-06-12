/*
 * Copyright 2026 [CopyrightOwner]
 */
package acme.labs;

import static org.assertj.core.api.Assertions.assertThat;

import acme.labs.common.persistence.RegisterDatabaseProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

@SpringBootTest
class ApplicationIntegrationTest implements RegisterDatabaseProperties {

    @Autowired
    ApplicationContext context;

    @Test
    void contextLoads() {
        assertThat(context).isNotNull();
    }
}
