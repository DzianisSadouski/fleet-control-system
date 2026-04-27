package by.bsuir.fleet.api.controller;

import by.bsuir.fleet.api.dto.PageResponse;
import by.bsuir.fleet.api.dto.user.UserDto;
import by.bsuir.fleet.api.dto.user.UserRequest;
import by.bsuir.fleet.application.service.AuthService;
import by.bsuir.fleet.application.service.UserAdministrationService;
import by.bsuir.fleet.domain.enums.RoleName;
import by.bsuir.fleet.security.CurrentUser;
import jakarta.validation.Valid;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    private final AuthService authService;
    private final UserAdministrationService userAdministrationService;

    public UserController(AuthService authService, UserAdministrationService userAdministrationService) {
        this.authService = authService;
        this.userAdministrationService = userAdministrationService;
    }

    @GetMapping("/me")
    public UserDto me(@AuthenticationPrincipal CurrentUser currentUser) {
        return authService.toDto(currentUser.getUser());
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public PageResponse<UserDto> list(@RequestParam Optional<String> q,
                                      @RequestParam Optional<RoleName> role,
                                      @RequestParam Optional<Boolean> active,
                                      @PageableDefault(size = 20, sort = "email") Pageable pageable) {
        return userAdministrationService.list(q, role, active, pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserDto get(@PathVariable Long id) {
        return userAdministrationService.get(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public UserDto create(@Valid @RequestBody UserRequest request) {
        return userAdministrationService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserDto update(@PathVariable Long id, @Valid @RequestBody UserRequest request) {
        return userAdministrationService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void deactivate(@PathVariable Long id) {
        userAdministrationService.deactivate(id);
    }
}
