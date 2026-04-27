package by.bsuir.fleet.domain.service;

import by.bsuir.fleet.domain.entity.Alert;
import by.bsuir.fleet.domain.entity.Vehicle;
import by.bsuir.fleet.domain.enums.AlertSeverity;
import by.bsuir.fleet.domain.enums.AlertType;

public final class AlertFactory {
    private AlertFactory() {}

    public static Alert of(Vehicle vehicle, AlertType type, AlertSeverity severity, String message) {
        Alert alert = new Alert();
        alert.setVehicle(vehicle);
        alert.setType(type);
        alert.setSeverity(severity);
        alert.setMessage(message);
        return alert;
    }
}
