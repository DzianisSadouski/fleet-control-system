package by.bsuir.fleet.infrastructure.persistence;

import by.bsuir.fleet.domain.entity.TelematicsDevice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TelematicsDeviceRepository extends JpaRepository<TelematicsDevice, Long> {
    Optional<TelematicsDevice> findByVehicleId(Long vehicleId);
}
