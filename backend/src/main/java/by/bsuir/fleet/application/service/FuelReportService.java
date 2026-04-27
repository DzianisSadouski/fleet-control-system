package by.bsuir.fleet.application.service;

import by.bsuir.fleet.api.dto.fuel.FuelReportDto;
import by.bsuir.fleet.common.exception.ResourceNotFoundException;
import by.bsuir.fleet.domain.entity.FuelTransaction;
import by.bsuir.fleet.domain.entity.TelemetryRecord;
import by.bsuir.fleet.domain.entity.Vehicle;
import by.bsuir.fleet.infrastructure.persistence.FuelTransactionRepository;
import by.bsuir.fleet.infrastructure.persistence.TelemetryRecordRepository;
import by.bsuir.fleet.infrastructure.persistence.VehicleRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FuelReportService {
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private final VehicleRepository vehicleRepository;
    private final FuelTransactionRepository fuelRepository;
    private final TelemetryRecordRepository telemetryRepository;

    public FuelReportService(VehicleRepository vehicleRepository,
                             FuelTransactionRepository fuelRepository,
                             TelemetryRecordRepository telemetryRepository) {
        this.vehicleRepository = vehicleRepository;
        this.fuelRepository = fuelRepository;
        this.telemetryRepository = telemetryRepository;
    }

    @Transactional(readOnly = true)
    public FuelReportDto report(Long vehicleId, Instant from, Instant to) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Автомобиль не найден: " + vehicleId));
        List<FuelTransaction> transactions = fuelRepository.findByVehicleIdAndTransactionTimeBetweenOrderByTransactionTime(vehicleId, from, to);
        List<TelemetryRecord> telemetry = telemetryRepository.findByVehicleIdAndRecordedAtBetweenOrderByRecordedAt(vehicleId, from, to);

        BigDecimal totalLiters = transactions.stream()
                .map(FuelTransaction::getLiters)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalAmount = transactions.stream()
                .map(FuelTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal distance = distance(telemetry, transactions);
        BigDecimal actual = distance.compareTo(BigDecimal.ZERO) > 0
                ? totalLiters.multiply(HUNDRED).divide(distance, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        BigDecimal expected = vehicle.getAverageConsumptionPer100km();
        BigDecimal deviation = expected.compareTo(BigDecimal.ZERO) > 0
                ? actual.subtract(expected).multiply(HUNDRED).divide(expected, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        boolean anomaly = deviation.compareTo(BigDecimal.valueOf(30)) > 0 || transactions.stream()
                .anyMatch(tx -> tx.getLiters().compareTo(vehicle.getTankCapacityLiters()) > 0);

        return new FuelReportDto(vehicle.getId(), vehicle.getPlateNumber(), from, to,
                totalLiters, totalAmount, distance, actual, expected, deviation, anomaly);
    }

    private BigDecimal distance(List<TelemetryRecord> telemetry, List<FuelTransaction> transactions) {
        if (telemetry.size() >= 2) {
            TelemetryRecord first = telemetry.stream().min(Comparator.comparing(TelemetryRecord::getRecordedAt)).orElseThrow();
            TelemetryRecord last = telemetry.stream().max(Comparator.comparing(TelemetryRecord::getRecordedAt)).orElseThrow();
            return last.getOdometerKm().subtract(first.getOdometerKm()).abs();
        }
        if (transactions.size() >= 2) {
            FuelTransaction first = transactions.getFirst();
            FuelTransaction last = transactions.getLast();
            return last.getOdometerKm().subtract(first.getOdometerKm()).abs();
        }
        return BigDecimal.ZERO;
    }
}
