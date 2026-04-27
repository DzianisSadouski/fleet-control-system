package by.bsuir.fleet.domain.entity;

import by.bsuir.fleet.domain.enums.DriverStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

@Entity
@Table(name = "drivers")
public class Driver extends BaseEntity {
    @Column(nullable = false, length = 160)
    private String fullName;
    @Column(nullable = false, unique = true, length = 80)
    private String licenseNumber;
    @Column(length = 40)
    private String phone;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private DriverStatus status = DriverStatus.AVAILABLE;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public DriverStatus getStatus() { return status; }
    public void setStatus(DriverStatus status) { this.status = status; }
}
