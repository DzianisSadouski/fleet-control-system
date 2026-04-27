package by.bsuir.fleet.api.controller;

import by.bsuir.fleet.api.dto.PageResponse;
import by.bsuir.fleet.api.dto.driver.DriverDto;
import by.bsuir.fleet.api.dto.driver.DriverRequest;
import by.bsuir.fleet.application.service.DriverService;
import by.bsuir.fleet.domain.enums.DriverStatus;
import jakarta.validation.Valid;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/drivers")
public class DriverController {
    private final DriverService driverService;

    public DriverController(DriverService driverService) {
        this.driverService = driverService;
    }

    @GetMapping
    public PageResponse<DriverDto> list(@RequestParam Optional<String> q,
                                        @RequestParam Optional<DriverStatus> status,
                                        @PageableDefault(size = 20, sort = "fullName") Pageable pageable) {
        return driverService.list(q, status, pageable);
    }

    @GetMapping("/{id}")
    public DriverDto get(@PathVariable Long id) {
        return driverService.get(id);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','DISPATCHER')")
    public DriverDto create(@Valid @RequestBody DriverRequest request) {
        return driverService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','DISPATCHER')")
    public DriverDto update(@PathVariable Long id, @Valid @RequestBody DriverRequest request) {
        return driverService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        driverService.delete(id);
    }
}
