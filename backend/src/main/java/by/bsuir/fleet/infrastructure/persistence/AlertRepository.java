        package by.bsuir.fleet.infrastructure.persistence;

        import by.bsuir.fleet.domain.entity.Alert;
        import org.springframework.data.jpa.repository.JpaRepository;
        import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

        public interface AlertRepository extends JpaRepository<Alert, Long> {
            Page<Alert> findByResolvedAtIsNull(Pageable pageable);
    long countByResolvedAtIsNull();
        }
