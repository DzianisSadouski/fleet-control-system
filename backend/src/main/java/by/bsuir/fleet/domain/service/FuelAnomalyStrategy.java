package by.bsuir.fleet.domain.service;

import java.util.Optional;

public interface FuelAnomalyStrategy {
    Optional<FuelAnomaly> detect(FuelAnalysisContext context);
}
