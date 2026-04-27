package by.bsuir.fleet.domain.service;

import by.bsuir.fleet.domain.entity.FuelTransaction;
import by.bsuir.fleet.domain.entity.TelemetryRecord;
import by.bsuir.fleet.domain.entity.Vehicle;
import java.util.List;

public record FuelAnalysisContext(
        Vehicle vehicle,
        FuelTransaction transaction,
        List<TelemetryRecord> recentTelemetry
) {}
