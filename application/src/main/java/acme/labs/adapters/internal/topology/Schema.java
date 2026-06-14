package acme.labs.adapters.internal.topology;

import java.util.List;

/*
 * This class enumerates the Topics and State Stores used by the application.
 * If you prefer another style of tracking your Topics and State Stores, you can
 * delete this class and replace it with your own.  The example topics and stores
 * given below are simply examples.
 *
 * The structure of this class is inspired by some example code from Confluent.
 */

public class Schema {

    public static List<String> allTopics() {
        return List.of(Topics.CLICK_EVENT_RECEIVED, Topics.CLICK_EVENT_DLQ);
    }

    // These are the topics used by the application.
    public static class Topics {
        public static final String CLICK_EVENT_RECEIVED = "acme.ecommerce.dev.traffic-simulator.click-event.received";
        public static final String CLICK_EVENT_DLQ = "acme.ecommerce.dev.traffic-simulator.click-event.received.dlq";

        private Topics() {
            // sealed
        }
    }

    // These are the state stores used by the application.
    public static class Stores {
        public static final String ITEMS_STORE = "example-app.items.store";

        private Stores() {
            // sealed
        }
    }

    private Schema() {
        // sealed
    }
}
