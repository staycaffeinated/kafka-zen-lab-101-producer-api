package acme.labs.domain.events;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Getter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public abstract sealed class ClickEvent permits ProductViewedEvent, ProductAddedToCartEvent {

    private String eventId;
    private String eventType;
    private Instant timestamp;
    private String userId;
    private String sessionId;
    private String correlationId;
    private String partitionKey;

    public String toString() {
        return "ClickEvent: eventId: '" + eventId + "'" + ", eventType: '"
                + eventType + "'" + ", timestamp: '"
                + timestamp + "'" + ", userId: '"
                + userId + "'" + ", sessionId: '"
                + sessionId + "'" + ", correlationId: '"
                + correlationId + "'" + ", partitionKey: '"
                + partitionKey + "'";
    }
}
