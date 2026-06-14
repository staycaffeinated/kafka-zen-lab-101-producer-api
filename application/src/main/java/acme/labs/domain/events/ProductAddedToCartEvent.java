package acme.labs.domain.events;

import lombok.Builder;
import lombok.Getter;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.util.Map;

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
public class ProductAddedToCartEvent extends ClickEvent {

    private String productId;
    private Map<String, Serializable> metadata;
}

