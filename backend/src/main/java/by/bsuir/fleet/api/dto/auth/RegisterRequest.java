package by.bsuir.fleet.api.dto.auth;

import by.bsuir.fleet.domain.enums.RoleName;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @Email @NotBlank String email,
        @NotBlank String fullName,
        @Size(min = 6) String password,
        @NotNull RoleName role
) {}
