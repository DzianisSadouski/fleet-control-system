package by.bsuir.fleet.infrastructure.persistence;

import by.bsuir.fleet.domain.entity.FuelCard;
import org.springframework.data.jpa.repository.JpaRepository;


public interface FuelCardRepository extends JpaRepository<FuelCard, Long> {

}
