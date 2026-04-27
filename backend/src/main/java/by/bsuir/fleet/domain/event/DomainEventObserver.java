package by.bsuir.fleet.domain.event;

public interface DomainEventObserver<T extends DomainEvent> {
    boolean supports(DomainEvent event);
    void onEvent(T event);

    @SuppressWarnings("unchecked")
    default void handleIfSupported(DomainEvent event) {
        if (supports(event)) {
            onEvent((T) event);
        }
    }
}
