package by.bsuir.fleet.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "telemetry_records")
public class TelemetryRecord extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicle_id")
    private Vehicle vehicle;
    @Column(nullable = false)
    private Instant recordedAt;
    @Column(nullable = false, precision = 10, scale = 6)
    private BigDecimal latitude;
    @Column(nullable = false, precision = 10, scale = 6)
    private BigDecimal longitude;
    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal speedKmh;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal odometerKm;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal fuelLevelLiters;
    @Column(nullable = false)
    private boolean engineOn = true;
    @Column(name = "external_temp_c", precision = 6, scale = 2)
    private BigDecimal externalTempC;

    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }
    public Instant getRecordedAt() { return recordedAt; }
    public void setRecordedAt(Instant recordedAt) { this.recordedAt = recordedAt; }
    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }
    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }
    public BigDecimal getSpeedKmh() { return speedKmh; }
    public void setSpeedKmh(BigDecimal speedKmh) { this.speedKmh = speedKmh; }
    public BigDecimal getOdometerKm() { return odometerKm; }
    public void setOdometerKm(BigDecimal odometerKm) { this.odometerKm = odometerKm; }
    public BigDecimal getFuelLevelLiters() { return fuelLevelLiters; }
    public void setFuelLevelLiters(BigDecimal fuelLevelLiters) { this.fuelLevelLiters = fuelLevelLiters; }
    public boolean isEngineOn() { return engineOn; }
    public void setEngineOn(boolean engineOn) { this.engineOn = engineOn; }
    public BigDecimal getExternalTempC() { return externalTempC; }
    public void setExternalTempC(BigDecimal externalTempC) { this.externalTempC = externalTempC; }
}
