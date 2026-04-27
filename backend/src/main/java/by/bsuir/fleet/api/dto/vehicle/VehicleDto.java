package by.bsuir.fleet.api.dto.vehicle;

import by.bsuir.fleet.domain.enums.FuelType;
import by.bsuir.fleet.domain.enums.VehicleStatus;
import java.math.BigDecimal;

public record VehicleDto(
        Long id,
        String plateNumber,
        String vin,
        String model,
        Integer manufactureYear,
        FuelType fuelType,
        BigDecimal tankCapacityLiters,
        BigDecimal averageConsumptionPer100km,
        BigDecimal odometerKm,
        VehicleStatus status,
        Long assignedDriverId,
        String assignedDriverName
) {}
