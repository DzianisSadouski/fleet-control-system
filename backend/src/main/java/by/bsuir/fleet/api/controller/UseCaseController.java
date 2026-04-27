package by.bsuir.fleet.api.controller;

import by.bsuir.fleet.api.dto.usecase.UseCaseInfoDto;
import by.bsuir.fleet.application.service.UseCaseCatalogService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/use-cases")
public class UseCaseController {
    private final UseCaseCatalogService useCaseCatalogService;

    public UseCaseController(UseCaseCatalogService useCaseCatalogService) {
        this.useCaseCatalogService = useCaseCatalogService;
    }

    @GetMapping
    public List<UseCaseInfoDto> list() {
        return useCaseCatalogService.listUseCases();
    }
}
