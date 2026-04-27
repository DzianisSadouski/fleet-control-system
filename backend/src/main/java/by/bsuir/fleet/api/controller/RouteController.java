package by.bsuir.fleet.api.controller;

import by.bsuir.fleet.api.dto.PageResponse;
import by.bsuir.fleet.api.dto.route.RouteAssignmentDto;
import by.bsuir.fleet.api.dto.route.RoutePlanRequest;
import by.bsuir.fleet.application.service.RoutePlanningService;
import by.bsuir.fleet.domain.enums.RouteStatus;
import jakarta.validation.Valid;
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
@RequestMapping("/api/v1/routes")
public class RouteController {
    private final RoutePlanningService routePlanningService;

    public RouteController(RoutePlanningService routePlanningService) {
        this.routePlanningService = routePlanningService;
    }

    @PostMapping("/plan")
    @PreAuthorize("hasAnyRole('ADMIN','DISPATCHER')")
    public RouteAssignmentDto plan(@Valid @RequestBody RoutePlanRequest request) {
        return routePlanningService.plan(request);
    }

    @GetMapping
    public PageResponse<RouteAssignmentDto> list(@RequestParam Optional<Long> vehicleId,
                                                 @PageableDefault(size = 20, sort = "startTime") Pageable pageable) {
        return routePlanningService.list(vehicleId, pageable);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','DISPATCHER')")
    public RouteAssignmentDto changeStatus(@PathVariable Long id, @RequestParam RouteStatus status) {
        return routePlanningService.changeStatus(id, status);
    }
}
