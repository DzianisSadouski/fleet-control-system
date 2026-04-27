package by.bsuir.fleet.api.dto.driver;

import by.bsuir.fleet.domain.enums.DriverStatus;

public record DriverDto(
        Long id,
        String fullName,
        String licenseNumber,
        String phone,
        DriverStatus status
) {}
