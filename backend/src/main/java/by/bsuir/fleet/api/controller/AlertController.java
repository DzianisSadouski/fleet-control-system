package by.bsuir.fleet.api.controller;

import by.bsuir.fleet.api.dto.PageResponse;
import by.bsuir.fleet.api.dto.alert.AlertDto;
import by.bsuir.fleet.application.service.AlertService;
import by.bsuir.fleet.security.CurrentUser;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/alerts")
public class AlertController {
    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping
    public PageResponse<AlertDto> list(@RequestParam(defaultValue = "true") boolean onlyOpen,
                                       @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return alertService.list(onlyOpen, pageable);
    }

    @PatchMapping("/{id}/resolve")
    @PreAuthorize("hasAnyRole('ADMIN','DISPATCHER')")
    public AlertDto resolve(@PathVariable Long id, @AuthenticationPrincipal CurrentUser currentUser) {
        return alertService.resolve(id, currentUser.getUsername());
    }
}
