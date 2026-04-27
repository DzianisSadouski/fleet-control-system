package by.bsuir.fleet.domain.entity;

import by.bsuir.fleet.domain.enums.RouteStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "route_assignments")
public class RouteAssignment extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicle_id")
    private Vehicle vehicle;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id")
    private Driver driver;
    @Column(nullable = false, length = 240)
    private String originAddress;
    @Column(nullable = false, length = 240)
    private String destinationAddress;
    @Column(nullable = false, precision = 10, scale = 6)
    private BigDecimal originLat;
    @Column(nullable = false, precision = 10, scale = 6)
    private BigDecimal originLon;
    @Column(nullable = false, precision = 10, scale = 6)
    private BigDecimal destinationLat;
    @Column(nullable = false, precision = 10, scale = 6)
    private BigDecimal destinationLon;
    private Instant startTime;
    private Instant endTime;
    @Column(precision = 10, scale = 2)
    private BigDecimal plannedDistanceKm;
    @Column(precision = 10, scale = 2)
    private BigDecimal actualDistanceKm;
    private Integer plannedDurationMinutes;
    @Column(length = 180)
    private String weatherSummary;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private RouteStatus status = RouteStatus.PLANNED;

    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }
    public Driver getDriver() { return driver; }
    public void setDriver(Driver driver) { this.driver = driver; }
    public String getOriginAddress() { return originAddress; }
    public void setOriginAddress(String originAddress) { this.originAddress = originAddress; }
    public String getDestinationAddress() { return destinationAddress; }
    public void setDestinationAddress(String destinationAddress) { this.destinationAddress = destinationAddress; }
    public BigDecimal getOriginLat() { return originLat; }
    public void setOriginLat(BigDecimal originLat) { this.originLat = originLat; }
    public BigDecimal getOriginLon() { return originLon; }
    public void setOriginLon(BigDecimal originLon) { this.originLon = originLon; }
    public BigDecimal getDestinationLat() { return destinationLat; }
    public void setDestinationLat(BigDecimal destinationLat) { this.destinationLat = destinationLat; }
    public BigDecimal getDestinationLon() { return destinationLon; }
    public void setDestinationLon(BigDecimal destinationLon) { this.destinationLon = destinationLon; }
    public Instant getStartTime() { return startTime; }
    public void setStartTime(Instant startTime) { this.startTime = startTime; }
    public Instant getEndTime() { return endTime; }
    public void setEndTime(Instant endTime) { this.endTime = endTime; }
    public BigDecimal getPlannedDistanceKm() { return plannedDistanceKm; }
    public void setPlannedDistanceKm(BigDecimal plannedDistanceKm) { this.plannedDistanceKm = plannedDistanceKm; }
    public BigDecimal getActualDistanceKm() { return actualDistanceKm; }
    public void setActualDistanceKm(BigDecimal actualDistanceKm) { this.actualDistanceKm = actualDistanceKm; }
    public Integer getPlannedDurationMinutes() { return plannedDurationMinutes; }
    public void setPlannedDurationMinutes(Integer plannedDurationMinutes) { this.plannedDurationMinutes = plannedDurationMinutes; }
    public String getWeatherSummary() { return weatherSummary; }
    public void setWeatherSummary(String weatherSummary) { this.weatherSummary = weatherSummary; }
    public RouteStatus getStatus() { return status; }
    public void setStatus(RouteStatus status) { this.status = status; }
}
