package by.bsuir.fleet.api.dto.driver;

import by.bsuir.fleet.domain.enums.DriverStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DriverRequest(
        @NotBlank String fullName,
        @NotBlank String licenseNumber,
        String phone,
        @NotNull DriverStatus status
) {}
