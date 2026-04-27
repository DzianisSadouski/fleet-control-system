package by.bsuir.fleet.domain.event;

import by.bsuir.fleet.domain.entity.FuelTransaction;
import java.time.Instant;

public record FuelTransactionRegisteredEvent(FuelTransaction transaction, Instant occurredAt) implements DomainEvent {
    public FuelTransactionRegisteredEvent(FuelTransaction transaction) {
        this(transaction, Instant.now());
    }
}
