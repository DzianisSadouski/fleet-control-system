package by.bsuir.fleet.api.dto.maintenance;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;

public record MaintenanceRequest(
        @NotNull Long vehicleId,
        @NotBlank String title,
        Instant dueAt,
        BigDecimal odometerDue,
        BigDecimal cost,
        String description
) {}
