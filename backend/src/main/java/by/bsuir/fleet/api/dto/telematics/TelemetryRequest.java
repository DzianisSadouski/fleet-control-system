package by.bsuir.fleet.api.dto.telematics;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;

public record TelemetryRequest(
        @NotNull Long vehicleId,
        Instant recordedAt,
        @NotNull BigDecimal latitude,
        @NotNull BigDecimal longitude,
        @DecimalMin("0.0") BigDecimal speedKmh,
        @DecimalMin("0.0") BigDecimal odometerKm,
        @DecimalMin("0.0") BigDecimal fuelLevelLiters,
        boolean engineOn,
        BigDecimal externalTempC
) {}
