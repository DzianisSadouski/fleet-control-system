package by.bsuir.fleet.api.dto.usecase;

public record UseCaseInfoDto(
        String beanName,
        String name,
        String description,
        String className
) {}
