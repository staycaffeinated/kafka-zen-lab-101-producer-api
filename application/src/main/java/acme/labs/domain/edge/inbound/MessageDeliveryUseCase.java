package acme.labs.domain.edge.in;

public interface MessageDeliveryUseCase {
    void publishMessages();

    void publishMessagesForNSeconds(int seconds);
}
