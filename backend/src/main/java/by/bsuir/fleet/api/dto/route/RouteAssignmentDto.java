package by.bsuir.fleet.api.dto.route;

import by.bsuir.fleet.domain.enums.RouteStatus;
import java.math.BigDecimal;
import java.time.Instant;

public record RouteAssignmentDto(
        Long id,
        Long vehicleId,
        String plateNumber,
        Long driverId,
        String driverName,
        String originAddress,
        String destinationAddress,
        BigDecimal originLat,
        BigDecimal originLon,
        BigDecimal destinationLat,
        BigDecimal destinationLon,
        Instant startTime,
        Instant endTime,
        BigDecimal plannedDistanceKm,
        BigDecimal actualDistanceKm,
        Integer plannedDurationMinutes,
        String weatherSummary,
        RouteStatus status
) {}
