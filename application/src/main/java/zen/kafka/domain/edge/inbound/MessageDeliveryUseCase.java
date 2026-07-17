package zen.kafka.domain.edge.inbound;

public interface MessageDeliveryUseCase {
    void publishMessages();

    void publishMessagesForNSeconds(int seconds);
}
