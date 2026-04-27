package by.bsuir.fleet.api.controller;

import by.bsuir.fleet.api.dto.PageResponse;
import by.bsuir.fleet.api.dto.fuel.FuelReportDto;
import by.bsuir.fleet.api.dto.fuel.FuelTransactionDto;
import by.bsuir.fleet.api.dto.fuel.FuelTransactionRequest;
import by.bsuir.fleet.application.service.FuelService;
import jakarta.validation.Valid;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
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
@RequestMapping("/api/v1/fuel")
public class FuelController {
    private final FuelService fuelService;

    public FuelController(FuelService fuelService) {
        this.fuelService = fuelService;
    }

    @PostMapping("/transactions")
    @PreAuthorize("hasAnyRole('ADMIN','DISPATCHER')")
    public FuelTransactionDto register(@Valid @RequestBody FuelTransactionRequest request) {
        return fuelService.register(request);
    }

    @GetMapping("/transactions")
    public PageResponse<FuelTransactionDto> list(@RequestParam Optional<Long> vehicleId,
                                                 @PageableDefault(size = 20, sort = "transactionTime") Pageable pageable) {
        return fuelService.list(vehicleId, pageable);
    }

    @GetMapping("/reports/vehicles/{vehicleId}")
    public FuelReportDto report(@PathVariable Long vehicleId,
                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {
        Instant end = to == null ? Instant.now() : to;
        Instant start = from == null ? end.minus(30, ChronoUnit.DAYS) : from;
        return fuelService.report(vehicleId, start, end);
    }
}
