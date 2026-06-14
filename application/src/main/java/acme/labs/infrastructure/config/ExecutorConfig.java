package acme.labs.infrastructure.config;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ExecutorConfig {
    @Bean(destroyMethod = "shutdownNow")
    public ScheduledExecutorService executorService() {
        return Executors.newScheduledThreadPool(5);
    }
}
