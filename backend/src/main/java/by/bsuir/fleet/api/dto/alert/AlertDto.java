package by.bsuir.fleet.api.dto.alert;

import by.bsuir.fleet.domain.enums.AlertSeverity;
import by.bsuir.fleet.domain.enums.AlertType;
import java.time.Instant;

public record AlertDto(
        Long id,
        Long vehicleId,
        String plateNumber,
        AlertType type,
        AlertSeverity severity,
        String message,
        Instant createdAt,
        Instant resolvedAt,
        String resolvedBy
) {}
