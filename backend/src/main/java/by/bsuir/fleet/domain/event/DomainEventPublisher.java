package by.bsuir.fleet.domain.event;

import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class DomainEventPublisher {
    private final List<DomainEventObserver<? extends DomainEvent>> observers;

    public DomainEventPublisher(List<DomainEventObserver<? extends DomainEvent>> observers) {
        this.observers = observers;
    }

    public <T extends DomainEvent> void publish(T event) {
        observers.forEach(observer -> observer.handleIfSupported(event));
    }
}
