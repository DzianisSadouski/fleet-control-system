package by.bsuir.fleet.api.dto.route;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;

public record RoutePlanRequest(
        @NotNull Long vehicleId,
        Long driverId,
        @NotBlank String originAddress,
        @NotBlank String destinationAddress,
        @NotNull BigDecimal originLat,
        @NotNull BigDecimal originLon,
        @NotNull BigDecimal destinationLat,
        @NotNull BigDecimal destinationLon,
        Instant startTime
) {}
