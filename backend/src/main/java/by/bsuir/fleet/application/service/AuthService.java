package by.bsuir.fleet.application.service;

import by.bsuir.fleet.api.dto.auth.AuthResponse;
import by.bsuir.fleet.api.dto.auth.LoginRequest;
import by.bsuir.fleet.api.dto.auth.RefreshTokenRequest;
import by.bsuir.fleet.api.dto.auth.RegisterRequest;
import by.bsuir.fleet.api.dto.user.UserDto;
import by.bsuir.fleet.application.annotation.BusinessUseCase;
import by.bsuir.fleet.common.exception.BusinessRuleException;
import by.bsuir.fleet.common.exception.ResourceNotFoundException;
import by.bsuir.fleet.domain.entity.RefreshToken;
import by.bsuir.fleet.domain.entity.Role;
import by.bsuir.fleet.domain.entity.User;
import by.bsuir.fleet.infrastructure.persistence.RefreshTokenRepository;
import by.bsuir.fleet.infrastructure.persistence.RoleRepository;
import by.bsuir.fleet.infrastructure.persistence.UserRepository;
import by.bsuir.fleet.security.JwtService;
import java.time.Instant;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@BusinessUseCase(name = "Аутентификация и управление сессией", description = "JWT-вход, refresh token и создание пользователей с ролями")
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final long refreshDays;

    public AuthService(AuthenticationManager authenticationManager,
                       JwtService jwtService,
                       UserRepository userRepository,
                       RoleRepository roleRepository,
                       RefreshTokenRepository refreshTokenRepository,
                       PasswordEncoder passwordEncoder,
                       @Value("${app.security.jwt.refresh-token-days}") long refreshDays) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.refreshDays = refreshDays;
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        User user = userRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));
        return issueTokens(user);
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new BusinessRuleException("Пользователь с таким email уже существует");
        }
        Role role = roleRepository.findByName(request.role())
                .orElseThrow(() -> new ResourceNotFoundException("Роль не найдена: " + request.role()));
        User user = new User();
        user.setEmail(request.email().toLowerCase());
        user.setFullName(request.fullName());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(role);
        user.setActive(true);
        return issueTokens(userRepository.save(user));
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        RefreshToken token = refreshTokenRepository.findByToken(request.refreshToken())
                .orElseThrow(() -> new BusinessRuleException("Refresh token не найден"));
        if (token.isRevoked() || token.getExpiresAt().isBefore(Instant.now())) {
            throw new BusinessRuleException("Refresh token истёк или отозван");
        }
        token.setRevoked(true);
        return issueTokens(token.getUser());
    }

    public UserDto toDto(User user) {
        return new UserDto(user.getId(), user.getEmail(), user.getFullName(), user.getRole().getName().name(), user.isActive());
    }

    private AuthResponse issueTokens(User user) {
        String accessToken = jwtService.generateAccessToken(user);
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setUser(user);
        refreshToken.setExpiresAt(Instant.now().plusSeconds(refreshDays * 24 * 60 * 60));
        refreshToken.setRevoked(false);
        refreshTokenRepository.save(refreshToken);
        return new AuthResponse(accessToken, refreshToken.getToken(), "Bearer", toDto(user));
    }
}
