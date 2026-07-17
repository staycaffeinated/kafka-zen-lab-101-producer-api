package zen.kafka.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "application")
public record ApplicationProperties(int defaultPageLimit, CorsProperties cors, ExecutorProperties executor) {

    public record CorsProperties(String allowedOrigins) {}

    public record ExecutorProperties(int threadPoolSize) {}
}
