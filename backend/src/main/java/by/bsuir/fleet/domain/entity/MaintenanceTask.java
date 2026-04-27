package by.bsuir.fleet.domain.entity;

import by.bsuir.fleet.domain.enums.MaintenanceStatus;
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
@Table(name = "maintenance_tasks")
public class MaintenanceTask extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicle_id")
    private Vehicle vehicle;
    @Column(nullable = false, length = 180)
    private String title;
    private Instant dueAt;
    @Column(precision = 12, scale = 2)
    private BigDecimal odometerDue;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private MaintenanceStatus status = MaintenanceStatus.PLANNED;
    @Column(precision = 12, scale = 2)
    private BigDecimal cost;
    @Column(length = 1000)
        private String description;

    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Instant getDueAt() { return dueAt; }
    public void setDueAt(Instant dueAt) { this.dueAt = dueAt; }
    public BigDecimal getOdometerDue() { return odometerDue; }
    public void setOdometerDue(BigDecimal odometerDue) { this.odometerDue = odometerDue; }
    public MaintenanceStatus getStatus() { return status; }
    public void setStatus(MaintenanceStatus status) { this.status = status; }
    public BigDecimal getCost() { return cost; }
    public void setCost(BigDecimal cost) { this.cost = cost; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
