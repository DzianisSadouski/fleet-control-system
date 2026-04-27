package by.bsuir.fleet.infrastructure.persistence;

import by.bsuir.fleet.domain.entity.FuelTransaction;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FuelTransactionRepository extends JpaRepository<FuelTransaction, Long> {
    Page<FuelTransaction> findByVehicleId(Long vehicleId, Pageable pageable);
    List<FuelTransaction> findByVehicleIdAndTransactionTimeBetweenOrderByTransactionTime(Long vehicleId, Instant from, Instant to);
}
