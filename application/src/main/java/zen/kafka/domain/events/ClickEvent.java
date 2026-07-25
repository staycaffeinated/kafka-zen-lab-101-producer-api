package zen.kafka.domain.events;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

@Getter
@SuperBuilder
@AllArgsConstructor
@ToString(exclude = {"userId", "sessionId", "correlationId"})
public abstract sealed class ClickEvent permits ProductViewedEvent, ProductAddedToCartEvent {

    private final String eventId;
    private final String eventType;
    private final Instant timestamp;
    private final String userId;
    private final String sessionId;
    private final String correlationId;
    private final String partitionKey;
}
