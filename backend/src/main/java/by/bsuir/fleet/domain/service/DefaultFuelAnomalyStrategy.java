package by.bsuir.fleet.domain.service;

import by.bsuir.fleet.domain.entity.TelemetryRecord;
import by.bsuir.fleet.domain.enums.AlertSeverity;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class DefaultFuelAnomalyStrategy implements FuelAnomalyStrategy {
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final BigDecimal MAX_DEVIATION_PERCENT = BigDecimal.valueOf(30);

    @Override
    public Optional<FuelAnomaly> detect(FuelAnalysisContext context) {
        if (context.transaction().getLiters().compareTo(context.vehicle().getTankCapacityLiters()) > 0) {
            return Optional.of(new FuelAnomaly(
                    AlertSeverity.CRITICAL,
                    "Заправка превышает объём бака: " + context.transaction().getLiters() + " л"
            ));
        }
        if (context.recentTelemetry().size() < 2) {
            return Optional.empty();
        }
        TelemetryRecord first = context.recentTelemetry().stream()
                .min(Comparator.comparing(TelemetryRecord::getRecordedAt))
                .orElseThrow();
        TelemetryRecord last = context.recentTelemetry().stream()
                .max(Comparator.comparing(TelemetryRecord::getRecordedAt))
                .orElseThrow();
        BigDecimal distance = last.getOdometerKm().subtract(first.getOdometerKm()).abs();
        if (distance.compareTo(BigDecimal.TEN) < 0) {
            return Optional.empty();
        }
        BigDecimal expected = context.vehicle().getAverageConsumptionPer100km();
        BigDecimal actual = context.transaction().getLiters()
                .multiply(HUNDRED)
                .divide(distance, 2, RoundingMode.HALF_UP);
        BigDecimal deviation = actual.subtract(expected)
                .multiply(HUNDRED)
                .divide(expected, 2, RoundingMode.HALF_UP);
        if (deviation.compareTo(MAX_DEVIATION_PERCENT) > 0) {
            return Optional.of(new FuelAnomaly(
                    AlertSeverity.WARNING,
                    "Расход выше нормы на " + deviation + "%: факт " + actual + " л/100 км, норма " + expected
            ));
        }
        return Optional.empty();
    }
}
