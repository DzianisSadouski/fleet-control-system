package by.bsuir.fleet.application.service;

import by.bsuir.fleet.api.dto.dashboard.DashboardDto;
import by.bsuir.fleet.application.annotation.BusinessUseCase;
import by.bsuir.fleet.domain.entity.FuelTransaction;
import by.bsuir.fleet.domain.entity.TelemetryRecord;
import by.bsuir.fleet.domain.entity.Vehicle;
import by.bsuir.fleet.domain.enums.DriverStatus;
import by.bsuir.fleet.domain.enums.VehicleStatus;
import by.bsuir.fleet.infrastructure.persistence.AlertRepository;
import by.bsuir.fleet.infrastructure.persistence.DriverRepository;
import by.bsuir.fleet.infrastructure.persistence.FuelTransactionRepository;
import by.bsuir.fleet.infrastructure.persistence.TelemetryRecordRepository;
import by.bsuir.fleet.infrastructure.persistence.VehicleRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@BusinessUseCase(name = "Оперативная панель автопарка", description = "Сводные показатели по ТС, тревогам, топливу и последним координатам")
public class DashboardFacade {
    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;
    private final AlertRepository alertRepository;
    private final FuelTransactionRepository fuelRepository;
    private final TelemetryRecordRepository telemetryRepository;

    public DashboardFacade(VehicleRepository vehicleRepository,
                           DriverRepository driverRepository,
                           AlertRepository alertRepository,
                           FuelTransactionRepository fuelRepository,
                           TelemetryRecordRepository telemetryRepository) {
        this.vehicleRepository = vehicleRepository;
        this.driverRepository = driverRepository;
        this.alertRepository = alertRepository;
        this.fuelRepository = fuelRepository;
        this.telemetryRepository = telemetryRepository;
    }

    @Transactional(readOnly = true)
    public DashboardDto dashboard() {
        List<Vehicle> vehicles = vehicleRepository.findAll();
        long active = vehicles.stream().filter(v -> v.getStatus() == VehicleStatus.ACTIVE).count();
        long availableDrivers = driverRepository.findAll().stream().filter(d -> d.getStatus() == DriverStatus.AVAILABLE).count();
        Instant monthStart = Instant.now().atZone(ZoneOffset.UTC).truncatedTo(ChronoUnit.DAYS).withDayOfMonth(1).toInstant();
        List<FuelTransaction> fuel = fuelRepository.findAll().stream()
                .filter(tx -> !tx.getTransactionTime().isBefore(monthStart))
                .toList();
        BigDecimal liters = fuel.stream().map(FuelTransaction::getLiters).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal amount = fuel.stream().map(FuelTransaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal avgConsumption = vehicles.isEmpty() ? BigDecimal.ZERO : vehicles.stream()
                .map(Vehicle::getAverageConsumptionPer100km)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(vehicles.size()), 2, RoundingMode.HALF_UP);
        List<DashboardDto.VehicleHealthDto> health = vehicles.stream()
                .limit(10)
                .map(this::health)
                .toList();
        return new DashboardDto(vehicles.size(), active, availableDrivers, alertRepository.countByResolvedAtIsNull(),
                amount, liters, avgConsumption, health);
    }

    private DashboardDto.VehicleHealthDto health(Vehicle vehicle) {
        Optional<TelemetryRecord> latest = telemetryRepository.findTopByVehicleIdOrderByRecordedAtDesc(vehicle.getId());
        return new DashboardDto.VehicleHealthDto(vehicle.getId(), vehicle.getPlateNumber(), vehicle.getModel(),
                latest.map(TelemetryRecord::getFuelLevelLiters).orElse(BigDecimal.ZERO),
                latest.map(TelemetryRecord::getOdometerKm).orElse(vehicle.getOdometerKm()),
                vehicle.getStatus().name(),
                latest.map(t -> t.getRecordedAt().toString()).orElse("нет данных"));
    }
}
