package by.bsuir.fleet.application.service;

import by.bsuir.fleet.api.dto.PageResponse;
import by.bsuir.fleet.api.dto.alert.AlertDto;
import by.bsuir.fleet.application.annotation.BusinessUseCase;
import by.bsuir.fleet.common.exception.ResourceNotFoundException;
import by.bsuir.fleet.domain.entity.Alert;
import by.bsuir.fleet.infrastructure.persistence.AlertRepository;
import java.time.Instant;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@BusinessUseCase(name = "Работа с тревогами", description = "Просмотр активных предупреждений и фиксация факта их обработки")
public class AlertService {
    private final AlertRepository alertRepository;

    public AlertService(AlertRepository alertRepository) {
        this.alertRepository = alertRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<AlertDto> list(boolean onlyOpen, Pageable pageable) {
        return PageResponse.from((onlyOpen ? alertRepository.findByResolvedAtIsNull(pageable) : alertRepository.findAll(pageable)).map(this::toDto));
    }

    @Transactional
    public AlertDto resolve(Long id, String userEmail) {
        Alert alert = alertRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Тревога не найдена: " + id));
        alert.setResolvedAt(Instant.now());
        alert.setResolvedBy(userEmail);
        return toDto(alertRepository.save(alert));
    }

    public AlertDto toDto(Alert alert) {
        return new AlertDto(alert.getId(),
                alert.getVehicle() == null ? null : alert.getVehicle().getId(),
                alert.getVehicle() == null ? null : alert.getVehicle().getPlateNumber(),
                alert.getType(), alert.getSeverity(), alert.getMessage(), alert.getCreatedAt(), alert.getResolvedAt(), alert.getResolvedBy());
    }
}
