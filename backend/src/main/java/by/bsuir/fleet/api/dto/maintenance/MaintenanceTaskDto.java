package by.bsuir.fleet.api.dto.maintenance;

import by.bsuir.fleet.domain.enums.MaintenanceStatus;
import java.math.BigDecimal;
import java.time.Instant;

public record MaintenanceTaskDto(
        Long id,
        Long vehicleId,
        String plateNumber,
        String title,
        Instant dueAt,
        BigDecimal odometerDue,
        MaintenanceStatus status,
        BigDecimal cost,
        String description
) {}
