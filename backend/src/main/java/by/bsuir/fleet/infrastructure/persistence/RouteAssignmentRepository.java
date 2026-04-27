        package by.bsuir.fleet.infrastructure.persistence;

        import by.bsuir.fleet.domain.entity.RouteAssignment;
        import org.springframework.data.jpa.repository.JpaRepository;
        import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

        public interface RouteAssignmentRepository extends JpaRepository<RouteAssignment, Long> {
            Page<RouteAssignment> findByVehicleId(Long vehicleId, Pageable pageable);
        }
