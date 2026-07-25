package zen.kafka.application.port.in;

public interface MessageDeliveryUseCase {
    void publishMessages();

    void publishMessagesForNSeconds(int seconds);
}
