package by.bsuir.fleet.api.controller;

import by.bsuir.fleet.api.dto.telematics.TelemetryDto;
import by.bsuir.fleet.api.dto.telematics.TelemetryRequest;
import by.bsuir.fleet.application.service.TelemetryService;
import jakarta.validation.Valid;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/telematics")
public class TelemetryController {
    private final TelemetryService telemetryService;

    public TelemetryController(TelemetryService telemetryService) {
        this.telemetryService = telemetryService;
    }

    @PostMapping("/records")
    public TelemetryDto receive(@Valid @RequestBody TelemetryRequest request) {
        return telemetryService.receive(request);
    }

    @PostMapping("/simulate/{vehicleId}")
    @PreAuthorize("hasAnyRole('ADMIN','DISPATCHER')")
    public TelemetryDto simulate(@PathVariable Long vehicleId) {
        return telemetryService.simulate(vehicleId);
    }

    @GetMapping("/vehicles/{vehicleId}/latest")
    public TelemetryDto latest(@PathVariable Long vehicleId) {
        return telemetryService.latest(vehicleId);
    }

    @GetMapping("/vehicles/{vehicleId}/track")
    public List<TelemetryDto> track(@PathVariable Long vehicleId,
                                    @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
                                    @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {
        Instant end = to == null ? Instant.now() : to;
        Instant start = from == null ? end.minus(24, ChronoUnit.HOURS) : from;
        return telemetryService.track(vehicleId, start, end);
    }
}
