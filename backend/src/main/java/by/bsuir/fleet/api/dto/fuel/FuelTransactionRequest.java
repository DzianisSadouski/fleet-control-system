package by.bsuir.fleet.api.dto.fuel;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;

public record FuelTransactionRequest(
        @NotNull Long vehicleId,
        Long driverId,
        Long fuelCardId,
        Instant transactionTime,
        @DecimalMin("0.01") BigDecimal liters,
        @DecimalMin("0.00") BigDecimal amount,
        String stationName,
        @DecimalMin("0.0") BigDecimal odometerKm
) {}
