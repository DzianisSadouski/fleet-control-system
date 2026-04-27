package by.bsuir.fleet.api.dto.fuel;

import java.math.BigDecimal;
import java.time.Instant;

public record FuelTransactionDto(
        Long id,
        Long vehicleId,
        String plateNumber,
        Long driverId,
        String driverName,
        Long fuelCardId,
        Instant transactionTime,
        BigDecimal liters,
        BigDecimal amount,
        String stationName,
        BigDecimal odometerKm
) {}
