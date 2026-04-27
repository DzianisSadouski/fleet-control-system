package by.bsuir.fleet.api.dto.auth;

import by.bsuir.fleet.api.dto.user.UserDto;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        UserDto user
) {}
