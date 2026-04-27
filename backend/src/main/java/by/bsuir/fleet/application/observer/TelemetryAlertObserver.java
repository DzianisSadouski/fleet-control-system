package by.bsuir.fleet.application.observer;

import by.bsuir.fleet.domain.entity.Alert;
import by.bsuir.fleet.domain.entity.TelemetryRecord;
import by.bsuir.fleet.domain.enums.AlertSeverity;
import by.bsuir.fleet.domain.enums.AlertType;
import by.bsuir.fleet.domain.event.DomainEvent;
import by.bsuir.fleet.domain.event.DomainEventObserver;
import by.bsuir.fleet.domain.event.TelemetryReceivedEvent;
import by.bsuir.fleet.domain.service.AlertFactory;
import by.bsuir.fleet.infrastructure.persistence.AlertRepository;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class TelemetryAlertObserver implements DomainEventObserver<TelemetryReceivedEvent> {
    private final AlertRepository alertRepository;

    public TelemetryAlertObserver(AlertRepository alertRepository) {
        this.alertRepository = alertRepository;
    }

    @Override
    public boolean supports(DomainEvent event) {
        return event instanceof TelemetryReceivedEvent;
    }

    @Override
    public void onEvent(TelemetryReceivedEvent event) {
        TelemetryRecord record = event.record();
        if (record.getSpeedKmh().compareTo(BigDecimal.valueOf(90)) > 0) {
            Alert alert = AlertFactory.of(record.getVehicle(), AlertType.OVERSPEED, AlertSeverity.WARNING,
                    "Превышение скорости: " + record.getSpeedKmh() + " км/ч");
            alertRepository.save(alert);
        }
        BigDecimal lowFuelThreshold = record.getVehicle().getTankCapacityLiters().multiply(BigDecimal.valueOf(0.15));
        if (record.getFuelLevelLiters().compareTo(lowFuelThreshold) < 0) {
            Alert alert = AlertFactory.of(record.getVehicle(), AlertType.LOW_FUEL, AlertSeverity.WARNING,
                    "Низкий уровень топлива: " + record.getFuelLevelLiters() + " л");
            alertRepository.save(alert);
        }
    }
}
