package by.bsuir.fleet.api.controller;

import by.bsuir.fleet.api.dto.PageResponse;
import by.bsuir.fleet.api.dto.maintenance.MaintenanceRequest;
import by.bsuir.fleet.api.dto.maintenance.MaintenanceTaskDto;
import by.bsuir.fleet.application.service.MaintenanceService;
import by.bsuir.fleet.domain.enums.MaintenanceStatus;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/maintenance")
public class MaintenanceController {
    private final MaintenanceService maintenanceService;

    public MaintenanceController(MaintenanceService maintenanceService) {
        this.maintenanceService = maintenanceService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','DISPATCHER')")
    public MaintenanceTaskDto create(@Valid @RequestBody MaintenanceRequest request) {
        return maintenanceService.create(request);
    }

    @GetMapping
    public PageResponse<MaintenanceTaskDto> list(@RequestParam Optional<MaintenanceStatus> status,
                                                 @PageableDefault(size = 20, sort = "dueAt") Pageable pageable) {
        return maintenanceService.list(status, pageable);
    }

    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('ADMIN','DISPATCHER')")
    public MaintenanceTaskDto complete(@PathVariable Long id, @RequestParam(required = false) BigDecimal cost) {
        return maintenanceService.complete(id, cost);
    }
}
