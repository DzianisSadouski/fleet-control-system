package by.bsuir.fleet.application.service;

import by.bsuir.fleet.api.dto.PageResponse;
import by.bsuir.fleet.api.dto.fuel.FuelReportDto;
import by.bsuir.fleet.api.dto.fuel.FuelTransactionDto;
import by.bsuir.fleet.api.dto.fuel.FuelTransactionRequest;
import by.bsuir.fleet.application.annotation.BusinessUseCase;
import by.bsuir.fleet.common.exception.ResourceNotFoundException;
import by.bsuir.fleet.domain.entity.Driver;
import by.bsuir.fleet.domain.entity.FuelCard;
import by.bsuir.fleet.domain.entity.FuelTransaction;
import by.bsuir.fleet.domain.entity.Vehicle;
import by.bsuir.fleet.domain.event.DomainEventPublisher;
import by.bsuir.fleet.domain.event.FuelTransactionRegisteredEvent;
import by.bsuir.fleet.infrastructure.persistence.DriverRepository;
import by.bsuir.fleet.infrastructure.persistence.FuelCardRepository;
import by.bsuir.fleet.infrastructure.persistence.FuelTransactionRepository;
import by.bsuir.fleet.infrastructure.persistence.VehicleRepository;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@BusinessUseCase(name = "Контроль расхода топлива", description = "Регистрация заправок, расчёт фактического расхода и выявление аномалий")
public class FuelService {
    private final FuelTransactionRepository fuelRepository;
    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;
    private final FuelCardRepository fuelCardRepository;
    private final FuelReportService fuelReportService;
    private final DomainEventPublisher eventPublisher;

    public FuelService(FuelTransactionRepository fuelRepository,
                       VehicleRepository vehicleRepository,
                       DriverRepository driverRepository,
                       FuelCardRepository fuelCardRepository,
                       FuelReportService fuelReportService,
                       DomainEventPublisher eventPublisher) {
        this.fuelRepository = fuelRepository;
        this.vehicleRepository = vehicleRepository;
        this.driverRepository = driverRepository;
        this.fuelCardRepository = fuelCardRepository;
        this.fuelReportService = fuelReportService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public FuelTransactionDto register(FuelTransactionRequest request) {
        Vehicle vehicle = vehicleRepository.findById(request.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Автомобиль не найден: " + request.vehicleId()));
        Driver driver = request.driverId() == null ? null : driverRepository.findById(request.driverId())
                .orElseThrow(() -> new ResourceNotFoundException("Водитель не найден: " + request.driverId()));
        FuelCard card = request.fuelCardId() == null ? null : fuelCardRepository.findById(request.fuelCardId())
                .orElseThrow(() -> new ResourceNotFoundException("Топливная карта не найдена: " + request.fuelCardId()));
        FuelTransaction tx = new FuelTransaction();
        tx.setVehicle(vehicle);
        tx.setDriver(driver);
        tx.setFuelCard(card);
        tx.setTransactionTime(request.transactionTime() == null ? Instant.now() : request.transactionTime());
        tx.setLiters(request.liters());
        tx.setAmount(request.amount());
        tx.setStationName(request.stationName());
        tx.setOdometerKm(request.odometerKm());
        if (request.odometerKm().compareTo(vehicle.getOdometerKm()) > 0) {
            vehicle.setOdometerKm(request.odometerKm());
        }
        FuelTransaction saved = fuelRepository.save(tx);
        eventPublisher.publish(new FuelTransactionRegisteredEvent(saved));
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<FuelTransactionDto> list(Optional<Long> vehicleId, Pageable pageable) {
        return PageResponse.from(vehicleId
                .map(id -> fuelRepository.findByVehicleId(id, pageable))
                .orElseGet(() -> fuelRepository.findAll(pageable))
                .map(this::toDto));
    }

    @Transactional(readOnly = true)
    public FuelReportDto report(Long vehicleId, Instant from, Instant to) {
        return fuelReportService.report(vehicleId, from, to);
    }

    public FuelTransactionDto toDto(FuelTransaction tx) {
        Driver driver = tx.getDriver();
        FuelCard card = tx.getFuelCard();
        return new FuelTransactionDto(
                tx.getId(),
                tx.getVehicle().getId(),
                tx.getVehicle().getPlateNumber(),
                driver == null ? null : driver.getId(),
                driver == null ? null : driver.getFullName(),
                card == null ? null : card.getId(),
                tx.getTransactionTime(),
                tx.getLiters(),
                tx.getAmount(),
                tx.getStationName(),
                tx.getOdometerKm()
        );
    }
}
