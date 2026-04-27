package by.bsuir.fleet.application.service;

import by.bsuir.fleet.api.dto.PageResponse;
import by.bsuir.fleet.api.dto.driver.DriverDto;
import by.bsuir.fleet.api.dto.driver.DriverRequest;
import by.bsuir.fleet.application.annotation.BusinessUseCase;
import by.bsuir.fleet.application.usecase.CrudUseCase;
import by.bsuir.fleet.common.exception.ResourceNotFoundException;
import by.bsuir.fleet.domain.entity.Driver;
import by.bsuir.fleet.domain.enums.DriverStatus;
import by.bsuir.fleet.infrastructure.persistence.DriverRepository;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@BusinessUseCase(name = "Управление водителями", description = "Создание, просмотр, фильтрация и изменение статусов водителей")
public class DriverService implements CrudUseCase<DriverDto, Long> {
    private final DriverRepository driverRepository;

    public DriverService(DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<DriverDto> list(Optional<String> q, Optional<DriverStatus> status, Pageable pageable) {
        Specification<Driver> spec = (root, query, cb) -> cb.conjunction();
        if (q.isPresent() && !q.get().isBlank()) {
            String like = "%" + q.get().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("fullName")), like),
                    cb.like(cb.lower(root.get("licenseNumber")), like)
            ));
        }
        if (status.isPresent()) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status.get()));
        }
        return PageResponse.from(driverRepository.findAll(spec, pageable).map(this::toDto));
    }

    @Override
    @Transactional(readOnly = true)
    public DriverDto get(Long id) {
        return toDto(getEntity(id));
    }

    @Transactional
    public DriverDto create(DriverRequest request) {
        Driver driver = new Driver();
        apply(driver, request);
        return toDto(driverRepository.save(driver));
    }

    @Transactional
    public DriverDto update(Long id, DriverRequest request) {
        Driver driver = getEntity(id);
        apply(driver, request);
        return toDto(driverRepository.save(driver));
    }


    @Transactional
    public void delete(Long id) {
        Driver driver = getEntity(id);
        driver.setStatus(DriverStatus.BLOCKED);
        driverRepository.save(driver);
    }

    @Transactional(readOnly = true)
    public Driver getEntity(Long id) {
        return driverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Водитель не найден: " + id));
    }

    private void apply(Driver driver, DriverRequest request) {
        driver.setFullName(request.fullName());
        driver.setLicenseNumber(request.licenseNumber());
        driver.setPhone(request.phone());
        driver.setStatus(request.status());
    }

    public DriverDto toDto(Driver driver) {
        return new DriverDto(driver.getId(), driver.getFullName(), driver.getLicenseNumber(), driver.getPhone(), driver.getStatus());
    }
}
