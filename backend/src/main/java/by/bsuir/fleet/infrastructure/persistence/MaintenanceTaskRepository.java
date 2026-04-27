        package by.bsuir.fleet.infrastructure.persistence;

        import by.bsuir.fleet.domain.entity.MaintenanceTask;
        import org.springframework.data.jpa.repository.JpaRepository;
        import by.bsuir.fleet.domain.enums.MaintenanceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

        public interface MaintenanceTaskRepository extends JpaRepository<MaintenanceTask, Long> {
            Page<MaintenanceTask> findByStatus(MaintenanceStatus status, Pageable pageable);
        }
