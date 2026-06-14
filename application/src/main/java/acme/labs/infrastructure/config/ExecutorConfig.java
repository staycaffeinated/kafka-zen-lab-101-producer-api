package acme.labs.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

@Configuration
public class ExecutorConfig {
    @Bean(destroyMethod="shutdown")
    public ScheduledExecutorService executorService() {
        return Executors.newScheduledThreadPool(5);
    }
}
