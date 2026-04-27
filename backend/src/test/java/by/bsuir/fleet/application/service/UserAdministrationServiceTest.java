package by.bsuir.fleet.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import by.bsuir.fleet.api.dto.user.UserDto;
import by.bsuir.fleet.api.dto.user.UserRequest;
import by.bsuir.fleet.domain.entity.Role;
import by.bsuir.fleet.domain.entity.User;
import by.bsuir.fleet.domain.enums.RoleName;
import by.bsuir.fleet.infrastructure.persistence.RoleRepository;
import by.bsuir.fleet.infrastructure.persistence.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserAdministrationServiceTest {
    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @InjectMocks
    private UserAdministrationService userAdministrationService;

    @Test
    void createEncodesPasswordAndAssignsRole() {
        Role dispatcherRole = new Role();
        dispatcherRole.setName(RoleName.ROLE_DISPATCHER);
        when(roleRepository.findByName(RoleName.ROLE_DISPATCHER)).thenReturn(Optional.of(dispatcherRole));
        when(passwordEncoder.encode("secret1")).thenReturn("hash");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(11L);
            return user;
        });

        UserDto dto = userAdministrationService.create(new UserRequest(
                "new@fleet.local",
                "Новый диспетчер",
                "secret1",
                RoleName.ROLE_DISPATCHER,
                true
        ));

        assertEquals(11L, dto.id());
        assertEquals("new@fleet.local", dto.email());
        assertEquals("ROLE_DISPATCHER", dto.role());
    }
}
