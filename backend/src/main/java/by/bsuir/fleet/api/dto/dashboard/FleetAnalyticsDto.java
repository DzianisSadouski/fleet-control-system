package by.bsuir.fleet.api.dto.dashboard;

import java.math.BigDecimal;
import java.util.List;

public record FleetAnalyticsDto(
        long telemetryRecords24h,
        long activeVehicles,
        long criticalOpenAlerts,
        BigDecimal totalFuelLiters,
        BigDecimal totalFuelAmount,
        BigDecimal averageRecordedFuelLevel,
        List<FleetFuelRankDto> topFuelConsumers
) {
    public record FleetFuelRankDto(
            Long vehicleId,
            String plateNumber,
            String model,
            BigDecimal liters,
            BigDecimal amount
    ) {}
}
