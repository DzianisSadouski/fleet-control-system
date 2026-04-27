package by.bsuir.fleet.application.service;

import by.bsuir.fleet.api.dto.telematics.TelemetryDto;
import by.bsuir.fleet.api.dto.telematics.TelemetryRequest;
import by.bsuir.fleet.application.annotation.BusinessUseCase;
import by.bsuir.fleet.common.exception.ResourceNotFoundException;
import by.bsuir.fleet.domain.entity.TelemetryRecord;
import by.bsuir.fleet.domain.entity.Vehicle;
import by.bsuir.fleet.domain.event.DomainEventPublisher;
import by.bsuir.fleet.domain.event.TelemetryReceivedEvent;
import by.bsuir.fleet.infrastructure.persistence.TelemetryRecordRepository;
import by.bsuir.fleet.infrastructure.persistence.VehicleRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@BusinessUseCase(name = "Приём и анализ телематики", description = "Получение GPS/скорости/топлива, кэширование последних координат в Redis")
public class TelemetryService {
    private final VehicleRepository vehicleRepository;
    private final TelemetryRecordRepository telemetryRepository;
    private final DomainEventPublisher eventPublisher;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final Random random = new Random();

    public TelemetryService(VehicleRepository vehicleRepository,
                            TelemetryRecordRepository telemetryRepository,
                            DomainEventPublisher eventPublisher,
                            StringRedisTemplate redisTemplate,
                            ObjectMapper objectMapper) {
        this.vehicleRepository = vehicleRepository;
        this.telemetryRepository = telemetryRepository;
        this.eventPublisher = eventPublisher;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public TelemetryDto receive(TelemetryRequest request) {
        Vehicle vehicle = vehicleRepository.findById(request.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Автомобиль не найден: " + request.vehicleId()));
        TelemetryRecord record = new TelemetryRecord();
        record.setVehicle(vehicle);
        record.setRecordedAt(request.recordedAt() == null ? Instant.now() : request.recordedAt());
        record.setLatitude(request.latitude());
        record.setLongitude(request.longitude());
        record.setSpeedKmh(request.speedKmh());
        record.setOdometerKm(request.odometerKm());
        record.setFuelLevelLiters(request.fuelLevelLiters());
        record.setEngineOn(request.engineOn());
        record.setExternalTempC(request.externalTempC());
        if (request.odometerKm().compareTo(vehicle.getOdometerKm()) > 0) {
            vehicle.setOdometerKm(request.odometerKm());
        }
        TelemetryRecord saved = telemetryRepository.save(record);
        TelemetryDto dto = toDto(saved);
        cacheLatest(dto);
        eventPublisher.publish(new TelemetryReceivedEvent(saved));
        return dto;
    }

    @Transactional(readOnly = true)
    public TelemetryDto latest(Long vehicleId) {
        return readLatestFromCache(vehicleId).orElseGet(() -> telemetryRepository.findTopByVehicleIdOrderByRecordedAtDesc(vehicleId)
                .map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Нет телеметрии для автомобиля: " + vehicleId)));
    }

    @Transactional(readOnly = true)
    public List<TelemetryDto> track(Long vehicleId, Instant from, Instant to) {
        return telemetryRepository.findByVehicleIdAndRecordedAtBetweenOrderByRecordedAt(vehicleId, from, to).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public TelemetryDto simulate(Long vehicleId) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Автомобиль не найден: " + vehicleId));
        Optional<TelemetryRecord> last = telemetryRepository.findTopByVehicleIdOrderByRecordedAtDesc(vehicleId);
        BigDecimal lat = last.map(TelemetryRecord::getLatitude).orElse(BigDecimal.valueOf(53.9023)).add(BigDecimal.valueOf(random.nextDouble(-0.003, 0.003)));
        BigDecimal lon = last.map(TelemetryRecord::getLongitude).orElse(BigDecimal.valueOf(27.5619)).add(BigDecimal.valueOf(random.nextDouble(-0.003, 0.003)));
        BigDecimal odo = last.map(TelemetryRecord::getOdometerKm).orElse(vehicle.getOdometerKm()).add(BigDecimal.valueOf(random.nextDouble(0.4, 4.2)));
        BigDecimal fuel = last.map(TelemetryRecord::getFuelLevelLiters).orElse(vehicle.getTankCapacityLiters().multiply(BigDecimal.valueOf(0.65)))
                .subtract(BigDecimal.valueOf(random.nextDouble(0.1, 0.8))).max(BigDecimal.ONE);
        TelemetryRequest request = new TelemetryRequest(vehicleId, Instant.now(), lat, lon,
                BigDecimal.valueOf(random.nextDouble(35, 105)), odo, fuel, true, BigDecimal.valueOf(random.nextDouble(-5, 25)));
        return receive(request);
    }

    public TelemetryDto toDto(TelemetryRecord record) {
        return new TelemetryDto(
                record.getId(),
                record.getVehicle().getId(),
                record.getVehicle().getPlateNumber(),
                record.getRecordedAt(),
                record.getLatitude(),
                record.getLongitude(),
                record.getSpeedKmh(),
                record.getOdometerKm(),
                record.getFuelLevelLiters(),
                record.isEngineOn(),
                record.getExternalTempC()
        );
    }

    private String cacheKey(Long vehicleId) {
        return "fleet:vehicle:" + vehicleId + ":latest";
    }

    private void cacheLatest(TelemetryDto dto) {
        try {
            redisTemplate.opsForValue().set(cacheKey(dto.vehicleId()), objectMapper.writeValueAsString(dto), Duration.ofMinutes(30));
        } catch (Exception ignored) {
            // Redis is an optimization; API must keep working during local demos even if cache is down.
        }
    }

    private Optional<TelemetryDto> readLatestFromCache(Long vehicleId) {
        try {
            String json = redisTemplate.opsForValue().get(cacheKey(vehicleId));
            if (json == null) {
                return Optional.empty();
            }
            return Optional.of(objectMapper.readValue(json, TelemetryDto.class));
        } catch (Exception ignored) {
            return Optional.empty();
        }
    }
}
