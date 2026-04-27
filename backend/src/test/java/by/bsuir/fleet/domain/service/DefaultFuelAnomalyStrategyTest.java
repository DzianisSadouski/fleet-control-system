package by.bsuir.fleet.domain.service;

import by.bsuir.fleet.domain.entity.FuelTransaction;
import by.bsuir.fleet.domain.entity.TelemetryRecord;
import by.bsuir.fleet.domain.entity.Vehicle;
import by.bsuir.fleet.domain.enums.FuelType;
import by.bsuir.fleet.domain.enums.VehicleStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class DefaultFuelAnomalyStrategyTest {
    private final DefaultFuelAnomalyStrategy strategy = new DefaultFuelAnomalyStrategy();

    @Test
    void detectsTransactionThatExceedsTankCapacity() {
        Vehicle vehicle = vehicle();
        FuelTransaction tx = transaction(vehicle, 90);
        FuelAnalysisContext context = new FuelAnalysisContext(vehicle, tx, List.of());
        Assertions.assertTrue(strategy.detect(context).isPresent());
    }

    @Test
    void ignoresNormalConsumption() {
        Vehicle vehicle = vehicle();
        FuelTransaction tx = transaction(vehicle, 10);
        TelemetryRecord start = telemetry(vehicle, 1000, Instant.now().minusSeconds(3600));
        TelemetryRecord finish = telemetry(vehicle, 1100, Instant.now());
        FuelAnalysisContext context = new FuelAnalysisContext(vehicle, tx, List.of(start, finish));
        Assertions.assertTrue(strategy.detect(context).isEmpty());
    }

    private Vehicle vehicle() {
        Vehicle vehicle = new Vehicle();
        vehicle.setId(1L);
        vehicle.setPlateNumber("TEST-1");
        vehicle.setVin("VINTEST0000000001");
        vehicle.setModel("Demo");
        vehicle.setFuelType(FuelType.DIESEL);
        vehicle.setStatus(VehicleStatus.ACTIVE);
        vehicle.setTankCapacityLiters(BigDecimal.valueOf(70));
        vehicle.setAverageConsumptionPer100km(BigDecimal.valueOf(10));
        vehicle.setOdometerKm(BigDecimal.valueOf(1000));
        return vehicle;
    }

    private FuelTransaction transaction(Vehicle vehicle, double liters) {
        FuelTransaction tx = new FuelTransaction();
        tx.setVehicle(vehicle);
        tx.setLiters(BigDecimal.valueOf(liters));
        tx.setAmount(BigDecimal.valueOf(100));
        tx.setTransactionTime(Instant.now());
        tx.setOdometerKm(BigDecimal.valueOf(1100));
        return tx;
    }

    private TelemetryRecord telemetry(Vehicle vehicle, double odometer, Instant at) {
        TelemetryRecord record = new TelemetryRecord();
        record.setVehicle(vehicle);
        record.setRecordedAt(at);
        record.setOdometerKm(BigDecimal.valueOf(odometer));
        record.setLatitude(BigDecimal.valueOf(53.9));
        record.setLongitude(BigDecimal.valueOf(27.56));
        record.setSpeedKmh(BigDecimal.valueOf(60));
        record.setFuelLevelLiters(BigDecimal.valueOf(40));
        return record;
    }
}
