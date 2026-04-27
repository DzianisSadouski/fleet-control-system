package by.bsuir.fleet.application.service;

import by.bsuir.fleet.api.dto.dashboard.FleetAnalyticsDto;
import by.bsuir.fleet.api.dto.dashboard.FleetAnalyticsDto.FleetFuelRankDto;
import by.bsuir.fleet.application.annotation.BusinessUseCase;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@BusinessUseCase(name = "Аналитика SQL-запросами", description = "Агрегирующая аналитика по топливу, телематике и тревогам через JdbcTemplate")
public class FleetAnalyticsQueryService {
    private final JdbcTemplate jdbcTemplate;

    public FleetAnalyticsQueryService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional(readOnly = true)
    public FleetAnalyticsDto analytics() {
        long telemetryRecords24h = number("""
                select count(*)
                from telemetry_records
                where recorded_at >= now() - interval '24 hours'
                """).longValue();
        long activeVehicles = number("""
                select count(*)
                from vehicles
                where status = 'ACTIVE'
                """).longValue();
        long criticalOpenAlerts = number("""
                select count(*)
                from alerts
                where resolved_at is null and severity = 'CRITICAL'
                """).longValue();
        BigDecimal totalFuelLiters = decimal("""
                select coalesce(sum(liters), 0)
                from fuel_transactions
                """);
        BigDecimal totalFuelAmount = decimal("""
                select coalesce(sum(amount), 0)
                from fuel_transactions
                """);
        BigDecimal averageRecordedFuelLevel = decimal("""
                select coalesce(round(avg(fuel_level_liters), 2), 0)
                from telemetry_records
                """);
        List<FleetFuelRankDto> topFuelConsumers = jdbcTemplate.query("""
                select v.id as vehicle_id,
                       v.plate_number,
                       v.model,
                       coalesce(sum(ft.liters), 0) as liters,
                       coalesce(sum(ft.amount), 0) as amount
                from vehicles v
                left join fuel_transactions ft on ft.vehicle_id = v.id
                group by v.id, v.plate_number, v.model
                order by liters desc, v.plate_number asc
                limit 5
                """, (rs, rowNum) -> new FleetFuelRankDto(
                rs.getLong("vehicle_id"),
                rs.getString("plate_number"),
                rs.getString("model"),
                rs.getBigDecimal("liters"),
                rs.getBigDecimal("amount")
        ));
        return new FleetAnalyticsDto(
                telemetryRecords24h,
                activeVehicles,
                criticalOpenAlerts,
                totalFuelLiters,
                totalFuelAmount,
                averageRecordedFuelLevel,
                topFuelConsumers
        );
    }

    private Number number(String sql) {
        Number value = jdbcTemplate.queryForObject(sql, Number.class);
        return value == null ? 0 : value;
    }

    private BigDecimal decimal(String sql) {
        BigDecimal value = jdbcTemplate.queryForObject(sql, BigDecimal.class);
        return value == null ? BigDecimal.ZERO : value;
    }
}
