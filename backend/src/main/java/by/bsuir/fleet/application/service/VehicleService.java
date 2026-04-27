package by.bsuir.fleet.application.service;

import by.bsuir.fleet.api.dto.PageResponse;
import by.bsuir.fleet.api.dto.vehicle.VehicleDto;
import by.bsuir.fleet.api.dto.vehicle.VehicleRequest;
import by.bsuir.fleet.application.annotation.BusinessUseCase;
import by.bsuir.fleet.application.usecase.CrudUseCase;
import by.bsuir.fleet.common.exception.ResourceNotFoundException;
import by.bsuir.fleet.domain.entity.Driver;
import by.bsuir.fleet.domain.entity.Vehicle;
import by.bsuir.fleet.domain.enums.VehicleStatus;
import by.bsuir.fleet.infrastructure.persistence.DriverRepository;
import by.bsuir.fleet.infrastructure.persistence.VehicleRepository;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@BusinessUseCase(name = "Управление автопарком", description = "CRUD автомобилей, назначение водителя, фильтрация по статусу")
public class VehicleService implements CrudUseCase<VehicleDto, Long> {
    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;

    public VehicleService(VehicleRepository vehicleRepository, DriverRepository driverRepository) {
        this.vehicleRepository = vehicleRepository;
        this.driverRepository = driverRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<VehicleDto> list(Optional<String> q, Optional<VehicleStatus> status, Pageable pageable) {
        Specification<Vehicle> spec = (root, query, cb) -> cb.conjunction();
        if (q.isPresent() && !q.get().isBlank()) {
            String like = "%" + q.get().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("plateNumber")), like),
                    cb.like(cb.lower(root.get("model")), like),
                    cb.like(cb.lower(root.get("vin")), like)
            ));
        }
        if (status.isPresent()) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status.get()));
        }
        return PageResponse.from(vehicleRepository.findAll(spec, pageable).map(this::toDto));
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleDto get(Long id) {
        return toDto(getEntity(id));
    }

    @Transactional
    public VehicleDto create(VehicleRequest request) {
        Vehicle vehicle = new Vehicle();
        apply(vehicle, request);
        return toDto(vehicleRepository.save(vehicle));
    }

    @Transactional
    public VehicleDto update(Long id, VehicleRequest request) {
        Vehicle vehicle = getEntity(id);
        apply(vehicle, request);
        return toDto(vehicleRepository.save(vehicle));
    }

    @Transactional
    public void delete(Long id) {
        Vehicle vehicle = getEntity(id);
        vehicle.setStatus(VehicleStatus.DECOMMISSIONED);
        vehicleRepository.save(vehicle);
    }

    @Transactional(readOnly = true)
    public Vehicle getEntity(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Автомобиль не найден: " + id));
    }

    public VehicleDto toDto(Vehicle vehicle) {
        Driver driver = vehicle.getAssignedDriver();
        return new VehicleDto(
                vehicle.getId(),
                vehicle.getPlateNumber(),
                vehicle.getVin(),
                vehicle.getModel(),
                vehicle.getManufactureYear(),
                vehicle.getFuelType(),
                vehicle.getTankCapacityLiters(),
                vehicle.getAverageConsumptionPer100km(),
                vehicle.getOdometerKm(),
                vehicle.getStatus(),
                driver == null ? null : driver.getId(),
                driver == null ? null : driver.getFullName()
        );
    }

    private void apply(Vehicle vehicle, VehicleRequest request) {
        vehicle.setPlateNumber(request.plateNumber());
        vehicle.setVin(request.vin());
        vehicle.setModel(request.model());
        vehicle.setManufactureYear(request.manufactureYear());
        vehicle.setFuelType(request.fuelType());
        vehicle.setTankCapacityLiters(request.tankCapacityLiters());
        vehicle.setAverageConsumptionPer100km(request.averageConsumptionPer100km());
        vehicle.setOdometerKm(request.odometerKm());
        vehicle.setStatus(request.status());
        vehicle.setAssignedDriver(request.assignedDriverId() == null ? null : driverRepository.findById(request.assignedDriverId())
                .orElseThrow(() -> new ResourceNotFoundException("Водитель не найден: " + request.assignedDriverId())));
    }
}
