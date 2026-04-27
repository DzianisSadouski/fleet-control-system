package by.bsuir.fleet.domain.service;

import by.bsuir.fleet.domain.enums.AlertSeverity;

public record FuelAnomaly(AlertSeverity severity, String message) {}
