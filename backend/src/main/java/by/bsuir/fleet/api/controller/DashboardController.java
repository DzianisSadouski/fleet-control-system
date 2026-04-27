package by.bsuir.fleet.api.controller;

import by.bsuir.fleet.api.dto.dashboard.DashboardDto;
import by.bsuir.fleet.api.dto.dashboard.FleetAnalyticsDto;
import by.bsuir.fleet.application.service.DashboardFacade;
import by.bsuir.fleet.application.service.FleetAnalyticsQueryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {
    private final DashboardFacade dashboardFacade;
    private final FleetAnalyticsQueryService analyticsQueryService;

    public DashboardController(DashboardFacade dashboardFacade, FleetAnalyticsQueryService analyticsQueryService) {
        this.dashboardFacade = dashboardFacade;
        this.analyticsQueryService = analyticsQueryService;
    }

    @GetMapping
    public DashboardDto dashboard() {
        return dashboardFacade.dashboard();
    }

    @GetMapping("/analytics")
    public FleetAnalyticsDto analytics() {
        return analyticsQueryService.analytics();
    }
}
