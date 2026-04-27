package by.bsuir.fleet.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "fuel_cards")
public class FuelCard extends BaseEntity {
    @Column(nullable = false, unique = true, length = 80)
    private String cardNumber;
    @Column(nullable = false, length = 120)
    private String provider;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal limitPerMonth;
    @Column(nullable = false)
    private boolean active = true;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id")
    private Vehicle vehicle;

    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }
    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }
    public BigDecimal getLimitPerMonth() { return limitPerMonth; }
    public void setLimitPerMonth(BigDecimal limitPerMonth) { this.limitPerMonth = limitPerMonth; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }
}
