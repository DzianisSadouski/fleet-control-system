package by.bsuir.fleet.api.dto.dashboard;

import java.math.BigDecimal;
import java.util.List;

public record DashboardDto(
        long vehiclesTotal,
        long vehiclesActive,
        long driversAvailable,
        long openAlerts,
        BigDecimal fuelSpentMonth,
        BigDecimal fuelLitersMonth,
        BigDecimal averageFleetConsumption,
        List<VehicleHealthDto> vehicleHealth
) {
    public record VehicleHealthDto(
            Long vehicleId,
            String plateNumber,
            String model,
            BigDecimal fuelLevelLiters,
            BigDecimal odometerKm,
            String status,
            String lastSeen
    ) {}
}
