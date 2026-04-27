package by.bsuir.fleet.api.dto.user;

import by.bsuir.fleet.domain.enums.RoleName;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UserRequest(
        @Email @NotBlank String email,
        @NotBlank String fullName,
        @Size(min = 6) String password,
        @NotNull RoleName role,
        boolean active
) {}
