package by.bsuir.fleet.domain.entity;

import by.bsuir.fleet.domain.enums.FuelType;
import by.bsuir.fleet.domain.enums.VehicleStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "vehicles")
public class Vehicle extends BaseEntity {
    @Column(nullable = false, unique = true, length = 40)
    private String plateNumber;
    @Column(nullable = false, unique = true, length = 40)
    private String vin;
    @Column(nullable = false, length = 120)
    private String model;
    private Integer manufactureYear;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private FuelType fuelType;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal tankCapacityLiters;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal averageConsumptionPer100km;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal odometerKm = BigDecimal.ZERO;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private VehicleStatus status = VehicleStatus.ACTIVE;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_driver_id")
    private Driver assignedDriver;

    public String getPlateNumber() { return plateNumber; }
    public void setPlateNumber(String plateNumber) { this.plateNumber = plateNumber; }
    public String getVin() { return vin; }
    public void setVin(String vin) { this.vin = vin; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public Integer getManufactureYear() { return manufactureYear; }
    public void setManufactureYear(Integer manufactureYear) { this.manufactureYear = manufactureYear; }
    public FuelType getFuelType() { return fuelType; }
    public void setFuelType(FuelType fuelType) { this.fuelType = fuelType; }
    public BigDecimal getTankCapacityLiters() { return tankCapacityLiters; }
    public void setTankCapacityLiters(BigDecimal tankCapacityLiters) { this.tankCapacityLiters = tankCapacityLiters; }
    public BigDecimal getAverageConsumptionPer100km() { return averageConsumptionPer100km; }
    public void setAverageConsumptionPer100km(BigDecimal averageConsumptionPer100km) { this.averageConsumptionPer100km = averageConsumptionPer100km; }
    public BigDecimal getOdometerKm() { return odometerKm; }
    public void setOdometerKm(BigDecimal odometerKm) { this.odometerKm = odometerKm; }
    public VehicleStatus getStatus() { return status; }
    public void setStatus(VehicleStatus status) { this.status = status; }
    public Driver getAssignedDriver() { return assignedDriver; }
    public void setAssignedDriver(Driver assignedDriver) { this.assignedDriver = assignedDriver; }
}
