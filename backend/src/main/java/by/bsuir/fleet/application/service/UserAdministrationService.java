package by.bsuir.fleet.application.service;

import by.bsuir.fleet.api.dto.PageResponse;
import by.bsuir.fleet.api.dto.user.UserDto;
import by.bsuir.fleet.api.dto.user.UserRequest;
import by.bsuir.fleet.application.annotation.BusinessUseCase;
import by.bsuir.fleet.common.exception.BusinessRuleException;
import by.bsuir.fleet.common.exception.ResourceNotFoundException;
import by.bsuir.fleet.domain.entity.Role;
import by.bsuir.fleet.domain.entity.User;
import by.bsuir.fleet.domain.enums.RoleName;
import by.bsuir.fleet.infrastructure.persistence.RoleRepository;
import by.bsuir.fleet.infrastructure.persistence.UserRepository;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@BusinessUseCase(name = "Администрирование пользователей", description = "Создание, редактирование, фильтрация и деактивация учетных записей с RBAC-ролями")
public class UserAdministrationService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserAdministrationService(UserRepository userRepository,
                                     RoleRepository roleRepository,
                                     PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public PageResponse<UserDto> list(Optional<String> q,
                                      Optional<RoleName> role,
                                      Optional<Boolean> active,
                                      Pageable pageable) {
        Specification<User> spec = (root, query, cb) -> cb.conjunction();
        if (q.isPresent() && !q.get().isBlank()) {
            String like = "%" + q.get().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("email")), like),
                    cb.like(cb.lower(root.get("fullName")), like)
            ));
        }
        if (role.isPresent()) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("role").get("name"), role.get()));
        }
        if (active.isPresent()) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("active"), active.get()));
        }
        return PageResponse.from(userRepository.findAll(spec, pageable).map(this::toDto));
    }

    @Transactional(readOnly = true)
    public UserDto get(Long id) {
        return toDto(getEntity(id));
    }

    @Transactional
    public UserDto create(UserRequest request) {
        if (request.password() == null || request.password().isBlank()) {
            throw new BusinessRuleException("Для нового пользователя необходимо задать пароль");
        }
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new BusinessRuleException("Пользователь с таким email уже существует");
        }
        User user = new User();
        apply(user, request, true);
        return toDto(userRepository.save(user));
    }

    @Transactional
    public UserDto update(Long id, UserRequest request) {
        User user = getEntity(id);
        if (userRepository.existsByEmailIgnoreCaseAndIdNot(request.email(), id)) {
            throw new BusinessRuleException("Пользователь с таким email уже существует");
        }
        ensureLastAdminStaysActive(user, request);
        apply(user, request, false);
        return toDto(userRepository.save(user));
    }

    @Transactional
    public void deactivate(Long id) {
        User user = getEntity(id);
        if (user.getRole().getName() == RoleName.ROLE_ADMIN
                && userRepository.countByRole_NameAndActiveTrue(RoleName.ROLE_ADMIN) <= 1) {
            throw new BusinessRuleException("Нельзя деактивировать последнего активного администратора");
        }
        user.setActive(false);
        userRepository.save(user);
    }

    private void apply(User user, UserRequest request, boolean newUser) {
        Role role = roleRepository.findByName(request.role())
                .orElseThrow(() -> new ResourceNotFoundException("Роль не найдена: " + request.role()));
        user.setEmail(request.email().trim().toLowerCase());
        user.setFullName(request.fullName().trim());
        user.setRole(role);
        user.setActive(request.active());
        if (newUser || (request.password() != null && !request.password().isBlank())) {
            user.setPasswordHash(passwordEncoder.encode(request.password()));
        }
    }

    private void ensureLastAdminStaysActive(User user, UserRequest request) {
        boolean adminLosesAccess = user.getRole().getName() == RoleName.ROLE_ADMIN
                && (!request.active() || request.role() != RoleName.ROLE_ADMIN);
        if (adminLosesAccess && userRepository.countByRole_NameAndActiveTrue(RoleName.ROLE_ADMIN) <= 1) {
            throw new BusinessRuleException("Нельзя удалить роль или активность у последнего администратора");
        }
    }

    private User getEntity(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден: " + id));
    }

    public UserDto toDto(User user) {
        return new UserDto(user.getId(), user.getEmail(), user.getFullName(), user.getRole().getName().name(), user.isActive());
    }
}
