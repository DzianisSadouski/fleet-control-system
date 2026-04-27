package by.bsuir.fleet.api.dto.fuel;

import java.math.BigDecimal;
import java.time.Instant;

public record FuelReportDto(
        Long vehicleId,
        String plateNumber,
        Instant from,
        Instant to,
        BigDecimal totalLiters,
        BigDecimal totalAmount,
        BigDecimal distanceKm,
        BigDecimal actualConsumptionPer100km,
        BigDecimal expectedConsumptionPer100km,
        BigDecimal deviationPercent,
        boolean anomalyDetected
) {}
