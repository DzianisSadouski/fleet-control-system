package by.bsuir.fleet.infrastructure.persistence;

import by.bsuir.fleet.domain.entity.TelemetryRecord;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TelemetryRecordRepository extends JpaRepository<TelemetryRecord, Long> {
    Optional<TelemetryRecord> findTopByVehicleIdOrderByRecordedAtDesc(Long vehicleId);
    List<TelemetryRecord> findTop50ByVehicleIdOrderByRecordedAtDesc(Long vehicleId);
    List<TelemetryRecord> findByVehicleIdAndRecordedAtBetweenOrderByRecordedAt(Long vehicleId, Instant from, Instant to);
}
