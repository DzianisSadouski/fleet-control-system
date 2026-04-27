package by.bsuir.fleet.domain.event;

import java.time.Instant;

public interface DomainEvent {
    Instant occurredAt();
}
