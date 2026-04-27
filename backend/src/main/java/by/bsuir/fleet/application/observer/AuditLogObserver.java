package by.bsuir.fleet.application.observer;

import by.bsuir.fleet.domain.entity.AuditLog;
import by.bsuir.fleet.domain.event.DomainEvent;
import by.bsuir.fleet.domain.event.DomainEventObserver;
import by.bsuir.fleet.domain.event.FuelTransactionRegisteredEvent;
import by.bsuir.fleet.domain.event.TelemetryReceivedEvent;
import by.bsuir.fleet.infrastructure.persistence.AuditLogRepository;
import org.springframework.stereotype.Component;

@Component
public class AuditLogObserver implements DomainEventObserver<DomainEvent> {
    private final AuditLogRepository auditLogRepository;

    public AuditLogObserver(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    public boolean supports(DomainEvent event) {
        return event instanceof TelemetryReceivedEvent || event instanceof FuelTransactionRegisteredEvent;
    }

    @Override
    public void onEvent(DomainEvent event) {
        AuditLog log = new AuditLog();
        log.setActor("system");
        if (event instanceof TelemetryReceivedEvent telemetry) {
            log.setAction("TELEMETRY_RECEIVED");
            log.setDetails("Vehicle " + telemetry.record().getVehicle().getPlateNumber() + " speed=" + telemetry.record().getSpeedKmh());
        } else if (event instanceof FuelTransactionRegisteredEvent fuel) {
            log.setAction("FUEL_TRANSACTION_REGISTERED");
            log.setDetails("Vehicle " + fuel.transaction().getVehicle().getPlateNumber() + " liters=" + fuel.transaction().getLiters());
        }
        auditLogRepository.save(log);
    }
}
