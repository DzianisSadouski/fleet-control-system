package by.bsuir.fleet.application.service;

import by.bsuir.fleet.api.dto.PageResponse;
import by.bsuir.fleet.api.dto.route.RouteAssignmentDto;
import by.bsuir.fleet.api.dto.route.RoutePlanRequest;
import by.bsuir.fleet.application.annotation.BusinessUseCase;
import by.bsuir.fleet.common.exception.ResourceNotFoundException;
import by.bsuir.fleet.domain.entity.Driver;
import by.bsuir.fleet.domain.entity.RouteAssignment;
import by.bsuir.fleet.domain.entity.Vehicle;
import by.bsuir.fleet.domain.enums.RouteStatus;
import by.bsuir.fleet.infrastructure.integration.OpenMeteoClient;
import by.bsuir.fleet.infrastructure.integration.OsrmRoutingClient;
import by.bsuir.fleet.infrastructure.integration.RouteEstimate;
import by.bsuir.fleet.infrastructure.persistence.DriverRepository;
import by.bsuir.fleet.infrastructure.persistence.RouteAssignmentRepository;
import by.bsuir.fleet.infrastructure.persistence.VehicleRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@BusinessUseCase(name = "Планирование маршрутов", description = "Создание рейсов с расчётом дистанции через OSRM и погодой через Open-Meteo")
public class RoutePlanningService {
    private final RouteAssignmentRepository routeRepository;
    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;
    private final OsrmRoutingClient routingClient;
    private final OpenMeteoClient weatherClient;

    public RoutePlanningService(RouteAssignmentRepository routeRepository,
                                VehicleRepository vehicleRepository,
                                DriverRepository driverRepository,
                                OsrmRoutingClient routingClient,
                                OpenMeteoClient weatherClient) {
        this.routeRepository = routeRepository;
        this.vehicleRepository = vehicleRepository;
        this.driverRepository = driverRepository;
        this.routingClient = routingClient;
        this.weatherClient = weatherClient;
    }

    @Transactional
    public RouteAssignmentDto plan(RoutePlanRequest request) {
        Vehicle vehicle = vehicleRepository.findById(request.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Автомобиль не найден: " + request.vehicleId()));
        Driver driver = request.driverId() == null ? vehicle.getAssignedDriver() : driverRepository.findById(request.driverId())
                .orElseThrow(() -> new ResourceNotFoundException("Водитель не найден: " + request.driverId()));
        RouteEstimate estimate = routingClient.estimate(request.originLat(), request.originLon(), request.destinationLat(), request.destinationLon())
                .orElseGet(() -> fallbackEstimate(request.originLat(), request.originLon(), request.destinationLat(), request.destinationLon()));
        String weather = weatherClient.current(request.originLat(), request.originLon())
                .map(w -> w.summary())
                .orElse("Погода недоступна: внешний API не ответил");

        RouteAssignment route = new RouteAssignment();
        route.setVehicle(vehicle);
        route.setDriver(driver);
        route.setOriginAddress(request.originAddress());
        route.setDestinationAddress(request.destinationAddress());
        route.setOriginLat(request.originLat());
        route.setOriginLon(request.originLon());
        route.setDestinationLat(request.destinationLat());
        route.setDestinationLon(request.destinationLon());
        route.setStartTime(request.startTime() == null ? Instant.now() : request.startTime());
        route.setPlannedDistanceKm(estimate.distanceKm());
        route.setPlannedDurationMinutes(estimate.durationMinutes());
        route.setWeatherSummary(weather);
        route.setStatus(RouteStatus.PLANNED);
        return toDto(routeRepository.save(route));
    }

    @Transactional(readOnly = true)
    public PageResponse<RouteAssignmentDto> list(Optional<Long> vehicleId, Pageable pageable) {
        return PageResponse.from(vehicleId
                .map(id -> routeRepository.findByVehicleId(id, pageable))
                .orElseGet(() -> routeRepository.findAll(pageable))
                .map(this::toDto));
    }

    @Transactional
    public RouteAssignmentDto changeStatus(Long id, RouteStatus status) {
        RouteAssignment route = routeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Маршрут не найден: " + id));
        route.setStatus(status);
        if (status == RouteStatus.IN_PROGRESS && route.getStartTime() == null) {
            route.setStartTime(Instant.now());
        }
        if (status == RouteStatus.COMPLETED) {
            route.setEndTime(Instant.now());
            route.setActualDistanceKm(route.getPlannedDistanceKm());
        }
        return toDto(routeRepository.save(route));
    }

    private RouteEstimate fallbackEstimate(BigDecimal originLat, BigDecimal originLon, BigDecimal destLat, BigDecimal destLon) {
        double earth = 6371.0;
        double lat1 = Math.toRadians(originLat.doubleValue());
        double lat2 = Math.toRadians(destLat.doubleValue());
        double dLat = Math.toRadians(destLat.subtract(originLat).doubleValue());
        double dLon = Math.toRadians(destLon.subtract(originLon).doubleValue());
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(lat1) * Math.cos(lat2) * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        BigDecimal distance = BigDecimal.valueOf(earth * c * 1.25).setScale(2, RoundingMode.HALF_UP);
        int minutes = Math.max(10, (int) Math.ceil(distance.doubleValue() / 55 * 60));
        return new RouteEstimate(distance, minutes);
    }

    public RouteAssignmentDto toDto(RouteAssignment route) {
        Driver driver = route.getDriver();
        return new RouteAssignmentDto(
                route.getId(),
                route.getVehicle().getId(),
                route.getVehicle().getPlateNumber(),
                driver == null ? null : driver.getId(),
                driver == null ? null : driver.getFullName(),
                route.getOriginAddress(),
                route.getDestinationAddress(),
                route.getOriginLat(),
                route.getOriginLon(),
                route.getDestinationLat(),
                route.getDestinationLon(),
                route.getStartTime(),
                route.getEndTime(),
                route.getPlannedDistanceKm(),
                route.getActualDistanceKm(),
                route.getPlannedDurationMinutes(),
                route.getWeatherSummary(),
                route.getStatus()
        );
    }
}
