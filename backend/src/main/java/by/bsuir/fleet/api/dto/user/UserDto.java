package by.bsuir.fleet.api.dto.user;

public record UserDto(
        Long id,
        String email,
        String fullName,
        String role,
        boolean active
) {}
