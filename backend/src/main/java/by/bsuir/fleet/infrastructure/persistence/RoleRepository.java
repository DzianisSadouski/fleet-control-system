        package by.bsuir.fleet.infrastructure.persistence;

        import by.bsuir.fleet.domain.entity.Role;
        import org.springframework.data.jpa.repository.JpaRepository;
        import by.bsuir.fleet.domain.enums.RoleName;
import java.util.Optional;

        public interface RoleRepository extends JpaRepository<Role, Long> {
            Optional<Role> findByName(RoleName name);
        }
