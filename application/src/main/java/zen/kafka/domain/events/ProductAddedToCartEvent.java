package zen.kafka.domain.events;

import java.io.Serializable;
import java.util.Map;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

/**
 * Builds an event that, in JSON, looks like this:
 * <code>
 * {
 * "event_type": "product.added_to_cart",
 * "user_id": "u_8821",
 * "session_id": "s_abc123",
 * "product_id": "p_42",
 * "timestamp": "2026-06-12T14:23:01Z",
 * "metadata": { "page": "search_results", "position": 3 }
 * }
 * </code>
 */
@Getter
@SuperBuilder
@ToString(callSuper = true)
public final class ProductAddedToCartEvent extends ClickEvent {

    private final String productId;
    private final Map<String, Serializable> metadata;
}
