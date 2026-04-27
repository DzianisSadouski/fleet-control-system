package by.bsuir.fleet.application.observer;

import by.bsuir.fleet.domain.entity.Alert;
import by.bsuir.fleet.domain.entity.FuelTransaction;
import by.bsuir.fleet.domain.enums.AlertType;
import by.bsuir.fleet.domain.event.DomainEvent;
import by.bsuir.fleet.domain.event.DomainEventObserver;
import by.bsuir.fleet.domain.event.FuelTransactionRegisteredEvent;
import by.bsuir.fleet.domain.service.AlertFactory;
import by.bsuir.fleet.domain.service.FuelAnalysisContext;
import by.bsuir.fleet.domain.service.FuelAnomalyStrategy;
import by.bsuir.fleet.infrastructure.persistence.AlertRepository;
import by.bsuir.fleet.infrastructure.persistence.TelemetryRecordRepository;
import org.springframework.stereotype.Component;

@Component
public class FuelAnomalyObserver implements DomainEventObserver<FuelTransactionRegisteredEvent> {
    private final FuelAnomalyStrategy strategy;
    private final TelemetryRecordRepository telemetryRepository;
    private final AlertRepository alertRepository;

    public FuelAnomalyObserver(FuelAnomalyStrategy strategy,
                               TelemetryRecordRepository telemetryRepository,
                               AlertRepository alertRepository) {
        this.strategy = strategy;
        this.telemetryRepository = telemetryRepository;
        this.alertRepository = alertRepository;
    }

    @Override
    public boolean supports(DomainEvent event) {
        return event instanceof FuelTransactionRegisteredEvent;
    }

    @Override
    public void onEvent(FuelTransactionRegisteredEvent event) {
        FuelTransaction tx = event.transaction();
        FuelAnalysisContext context = new FuelAnalysisContext(
                tx.getVehicle(),
                tx,
                telemetryRepository.findTop50ByVehicleIdOrderByRecordedAtDesc(tx.getVehicle().getId())
        );
        strategy.detect(context).ifPresent(anomaly -> {
            Alert alert = AlertFactory.of(tx.getVehicle(), AlertType.FUEL_ANOMALY, anomaly.severity(), anomaly.message());
            alertRepository.save(alert);
        });
    }
}
