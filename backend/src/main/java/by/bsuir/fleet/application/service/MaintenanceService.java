package by.bsuir.fleet.application.service;

import by.bsuir.fleet.api.dto.PageResponse;
import by.bsuir.fleet.api.dto.maintenance.MaintenanceRequest;
import by.bsuir.fleet.api.dto.maintenance.MaintenanceTaskDto;
import by.bsuir.fleet.application.annotation.BusinessUseCase;
import by.bsuir.fleet.common.exception.ResourceNotFoundException;
import by.bsuir.fleet.domain.entity.Alert;
import by.bsuir.fleet.domain.entity.MaintenanceTask;
import by.bsuir.fleet.domain.entity.Vehicle;
import by.bsuir.fleet.domain.enums.AlertSeverity;
import by.bsuir.fleet.domain.enums.AlertType;
import by.bsuir.fleet.domain.enums.MaintenanceStatus;
import by.bsuir.fleet.domain.service.AlertFactory;
import by.bsuir.fleet.infrastructure.persistence.AlertRepository;
import by.bsuir.fleet.infrastructure.persistence.MaintenanceTaskRepository;
import by.bsuir.fleet.infrastructure.persistence.VehicleRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@BusinessUseCase(name = "Планирование ТО", description = "Создание задач техобслуживания и контроль просроченных работ")
public class MaintenanceService {
    private final MaintenanceTaskRepository taskRepository;
    private final VehicleRepository vehicleRepository;
    private final AlertRepository alertRepository;

    public MaintenanceService(MaintenanceTaskRepository taskRepository,
                              VehicleRepository vehicleRepository,
                              AlertRepository alertRepository) {
        this.taskRepository = taskRepository;
        this.vehicleRepository = vehicleRepository;
        this.alertRepository = alertRepository;
    }

    @Transactional
    public MaintenanceTaskDto create(MaintenanceRequest request) {
        Vehicle vehicle = vehicleRepository.findById(request.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Автомобиль не найден: " + request.vehicleId()));
        MaintenanceTask task = new MaintenanceTask();
        task.setVehicle(vehicle);
        task.setTitle(request.title());
        task.setDueAt(request.dueAt());
        task.setOdometerDue(request.odometerDue());
        task.setCost(request.cost());
        task.setDescription(request.description());
        task.setStatus(MaintenanceStatus.PLANNED);
        MaintenanceTask saved = taskRepository.save(task);
        createDueAlertIfNeeded(saved);
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<MaintenanceTaskDto> list(Optional<MaintenanceStatus> status, Pageable pageable) {
        return PageResponse.from(status
                .map(s -> taskRepository.findByStatus(s, pageable))
                .orElseGet(() -> taskRepository.findAll(pageable))
                .map(this::toDto));
    }

    @Transactional
    public MaintenanceTaskDto complete(Long id, BigDecimal cost) {
        MaintenanceTask task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Задача ТО не найдена: " + id));
        task.setStatus(MaintenanceStatus.DONE);
        if (cost != null) {
            task.setCost(cost);
        }
        return toDto(taskRepository.save(task));
    }

    private void createDueAlertIfNeeded(MaintenanceTask task) {
        boolean dueByOdometer = task.getOdometerDue() != null && task.getVehicle().getOdometerKm().compareTo(task.getOdometerDue()) >= 0;
        boolean dueByDate = task.getDueAt() != null && task.getDueAt().isBefore(Instant.now().plusSeconds(3 * 24 * 60 * 60));
        if (dueByOdometer || dueByDate) {
            Alert alert = AlertFactory.of(task.getVehicle(), AlertType.MAINTENANCE_DUE, AlertSeverity.WARNING,
                    "Требуется ТО: " + task.getTitle());
            alertRepository.save(alert);
        }
    }

    public MaintenanceTaskDto toDto(MaintenanceTask task) {
        return new MaintenanceTaskDto(task.getId(), task.getVehicle().getId(), task.getVehicle().getPlateNumber(),
                task.getTitle(), task.getDueAt(), task.getOdometerDue(), task.getStatus(), task.getCost(), task.getDescription());
    }
}
