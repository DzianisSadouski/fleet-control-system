package by.bsuir.fleet.api.dto.telematics;

import java.math.BigDecimal;
import java.time.Instant;

public record TelemetryDto(
        Long id,
        Long vehicleId,
        String plateNumber,
        Instant recordedAt,
        BigDecimal latitude,
        BigDecimal longitude,
        BigDecimal speedKmh,
        BigDecimal odometerKm,
        BigDecimal fuelLevelLiters,
        boolean engineOn,
        BigDecimal externalTempC
) {}
