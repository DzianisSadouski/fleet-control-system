package by.bsuir.fleet.domain.event;

import by.bsuir.fleet.domain.entity.TelemetryRecord;
import java.time.Instant;

public record TelemetryReceivedEvent(TelemetryRecord record, Instant occurredAt) implements DomainEvent {
    public TelemetryReceivedEvent(TelemetryRecord record) {
        this(record, Instant.now());
    }
}
