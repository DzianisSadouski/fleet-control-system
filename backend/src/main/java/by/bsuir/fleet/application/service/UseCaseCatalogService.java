package by.bsuir.fleet.application.service;

import by.bsuir.fleet.api.dto.usecase.UseCaseInfoDto;
import by.bsuir.fleet.application.annotation.BusinessUseCase;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import org.springframework.aop.support.AopUtils;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

@Service
public class UseCaseCatalogService {
    private static final List<UseCaseInfoDto> FUNCTIONAL_USE_CASES = List.of(
            uc("UC-01", "Авторизация пользователя", "Проверка email и пароля, выдача JWT и refresh token"),
            uc("UC-02", "Обновление сессии", "Продление доступа через refresh token без повторного ввода пароля"),
            uc("UC-03", "Администрирование пользователей", "Создание, редактирование, фильтрация и деактивация пользователей"),
            uc("UC-04", "Просмотр автопарка", "Поиск и фильтрация автомобилей по номеру, VIN, модели и статусу"),
            uc("UC-05", "Добавление автомобиля", "Регистрация транспортного средства, нормы расхода и пробега"),
            uc("UC-06", "Редактирование автомобиля", "Изменение параметров автомобиля и назначенного водителя"),
            uc("UC-07", "Списание автомобиля", "Мягкое удаление автомобиля через статус DECOMMISSIONED"),
            uc("UC-08", "Просмотр водителей", "Справочник водителей с фильтрацией по ФИО, правам и статусу"),
            uc("UC-09", "Добавление водителя", "Регистрация водителя и номера водительского удостоверения"),
            uc("UC-10", "Редактирование водителя", "Изменение контактных данных и операционного статуса"),
            uc("UC-11", "Блокировка водителя", "Мягкое удаление водителя через статус BLOCKED"),
            uc("UC-12", "Прием телематики", "Запись координат, скорости, пробега и уровня топлива"),
            uc("UC-13", "Симуляция телематики", "Генерация тестовых показаний для демонстрации работы системы"),
            uc("UC-14", "Регистрация заправки", "Фиксация литров, стоимости, АЗС, пробега и топливной карты"),
            uc("UC-15", "Контроль аномалий топлива", "Выявление превышения объема бака и повышенного расхода"),
            uc("UC-16", "Планирование маршрута", "Расчет рейса с учетом расстояния, времени и погодных данных"),
            uc("UC-17", "Планирование ТО", "Создание сервисных задач по сроку и пробегу"),
            uc("UC-18", "Обработка тревог", "Просмотр и закрытие тревог по телематике, топливу и обслуживанию"),
            uc("UC-19", "Оперативная панель", "Сводные показатели по автопарку, топливу и критическим событиям"),
            uc("UC-20", "SQL-аналитика", "Агрегированные показатели по топливу и телематике через JdbcTemplate")
    );

    private final ApplicationContext applicationContext;

    public UseCaseCatalogService(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    public List<UseCaseInfoDto> listUseCases() {
        Stream<UseCaseInfoDto> reflected = applicationContext.getBeansWithAnnotation(BusinessUseCase.class).entrySet().stream()
                .map(entry -> {
                    Class<?> targetClass = AopUtils.getTargetClass(entry.getValue());
                    BusinessUseCase annotation = targetClass.getAnnotation(BusinessUseCase.class);
                    return new UseCaseInfoDto(entry.getKey(), annotation.name(), annotation.description(), targetClass.getName());
                });
        return Stream.concat(FUNCTIONAL_USE_CASES.stream(), reflected)
                .sorted(Comparator.comparing(UseCaseInfoDto::beanName))
                .toList();
    }

    private static UseCaseInfoDto uc(String code, String name, String description) {
        return new UseCaseInfoDto(code, name, description, "Functional requirements catalog");
    }
}
