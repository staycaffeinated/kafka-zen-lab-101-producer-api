package acme.labs.domain.events;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Getter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class ClickEvent {

    // for example, "evt-7f8a9b12-4c3d-4e5f-8a1b-9c8d7e6f5a4b"
    private String eventId;

    // For example, "user.activity.session",
    private String eventType;

    // For example, "2026-06-12T14:23:01Z"
    private String timestamp;

    // for example, "usr_88329"
    private String userId;

    // for example, "sess-abc-123456"
    private String sessionId;

    // for example, "req-9876543210"
    private String correlationId;

    // for example, "user_88329",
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
