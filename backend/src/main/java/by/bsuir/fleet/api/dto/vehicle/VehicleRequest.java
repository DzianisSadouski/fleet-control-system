package by.bsuir.fleet.api.dto.vehicle;

import by.bsuir.fleet.domain.enums.FuelType;
import by.bsuir.fleet.domain.enums.VehicleStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record VehicleRequest(
        @NotBlank String plateNumber,
        @NotBlank String vin,
        @NotBlank String model,
        Integer manufactureYear,
        @NotNull FuelType fuelType,
        @DecimalMin("1.0") BigDecimal tankCapacityLiters,
        @DecimalMin("0.1") BigDecimal averageConsumptionPer100km,
        @DecimalMin("0.0") BigDecimal odometerKm,
        @NotNull VehicleStatus status,
        Long assignedDriverId
) {}
