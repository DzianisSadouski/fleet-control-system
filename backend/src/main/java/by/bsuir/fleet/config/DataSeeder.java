package by.bsuir.fleet.config;

import by.bsuir.fleet.domain.entity.Alert;
import by.bsuir.fleet.domain.entity.Driver;
import by.bsuir.fleet.domain.entity.FuelCard;
import by.bsuir.fleet.domain.entity.FuelTransaction;
import by.bsuir.fleet.domain.entity.MaintenanceTask;
import by.bsuir.fleet.domain.entity.Role;
import by.bsuir.fleet.domain.entity.TelematicsDevice;
import by.bsuir.fleet.domain.entity.TelemetryRecord;
import by.bsuir.fleet.domain.entity.User;
import by.bsuir.fleet.domain.entity.Vehicle;
import by.bsuir.fleet.domain.enums.AlertSeverity;
import by.bsuir.fleet.domain.enums.AlertType;
import by.bsuir.fleet.domain.enums.DriverStatus;
import by.bsuir.fleet.domain.enums.FuelType;
import by.bsuir.fleet.domain.enums.MaintenanceStatus;
import by.bsuir.fleet.domain.enums.RoleName;
import by.bsuir.fleet.domain.enums.VehicleStatus;
import by.bsuir.fleet.infrastructure.persistence.AlertRepository;
import by.bsuir.fleet.infrastructure.persistence.DriverRepository;
import by.bsuir.fleet.infrastructure.persistence.FuelCardRepository;
import by.bsuir.fleet.infrastructure.persistence.FuelTransactionRepository;
import by.bsuir.fleet.infrastructure.persistence.MaintenanceTaskRepository;
import by.bsuir.fleet.infrastructure.persistence.RoleRepository;
import by.bsuir.fleet.infrastructure.persistence.TelematicsDeviceRepository;
import by.bsuir.fleet.infrastructure.persistence.TelemetryRecordRepository;
import by.bsuir.fleet.infrastructure.persistence.UserRepository;
import by.bsuir.fleet.infrastructure.persistence.VehicleRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

@Configuration
public class DataSeeder {
    @Bean
    @Transactional
    CommandLineRunner seedDemoData(RoleRepository roleRepository,
                                   UserRepository userRepository,
                                   DriverRepository driverRepository,
                                   VehicleRepository vehicleRepository,
                                   TelematicsDeviceRepository deviceRepository,
                                   TelemetryRecordRepository telemetryRepository,
                                   FuelCardRepository fuelCardRepository,
                                   FuelTransactionRepository fuelRepository,
                                   MaintenanceTaskRepository maintenanceRepository,
                                   AlertRepository alertRepository,
                                   PasswordEncoder passwordEncoder) {
        return args -> {
            for (RoleName roleName : RoleName.values()) {
                roleRepository.findByName(roleName).orElseGet(() -> {
                    Role role = new Role();
                    role.setName(roleName);
                    return roleRepository.save(role);
                });
            }
            if (userRepository.existsByEmailIgnoreCase("admin@fleet.local")) {
                return;
            }
            createUser(userRepository, roleRepository, passwordEncoder, "admin@fleet.local", "Администратор", "admin123", RoleName.ROLE_ADMIN);
            createUser(userRepository, roleRepository, passwordEncoder, "dispatcher@fleet.local", "Диспетчер", "dispatcher123", RoleName.ROLE_DISPATCHER);
            createUser(userRepository, roleRepository, passwordEncoder, "analyst@fleet.local", "Аналитик", "analyst123", RoleName.ROLE_ANALYST);

            Driver ivan = driverRepository.save(driver("Иван Петров", "AB1234567", "+375291112233", DriverStatus.AVAILABLE));
            Driver olga = driverRepository.save(driver("Ольга Соколова", "CD7654321", "+375292223344", DriverStatus.ON_ROUTE));
            Driver nikita = driverRepository.save(driver("Никита Орлов", "EF2222222", "+375293334455", DriverStatus.AVAILABLE));

            Vehicle sprinter = vehicleRepository.save(vehicle("7788 МР-7", "WDB9066331S000001", "Mercedes-Benz Sprinter", 2020, FuelType.DIESEL, 75, 10.8, 148320, VehicleStatus.ACTIVE, ivan));
            Vehicle transit = vehicleRepository.save(vehicle("1122 АВ-7", "WF0XXXTTGXKK00002", "Ford Transit", 2021, FuelType.DIESEL, 80, 11.4, 93400, VehicleStatus.ACTIVE, olga));
            Vehicle caddy = vehicleRepository.save(vehicle("4455 ТК-7", "WV1ZZZ2KZMX000003", "Volkswagen Caddy", 2019, FuelType.DIESEL, 60, 7.2, 187510, VehicleStatus.MAINTENANCE, nikita));

            deviceRepository.save(device("356307042441013", "Teltonika", sprinter));
            deviceRepository.save(device("356307042441014", "Teltonika", transit));
            deviceRepository.save(device("356307042441015", "Galileosky", caddy));

            FuelCard card1 = fuelCardRepository.save(fuelCard("FC-100-7788", "Белоруснефть", 2500, sprinter));
            FuelCard card2 = fuelCardRepository.save(fuelCard("FC-100-1122", "Лукойл", 2700, transit));

            seedTelemetry(telemetryRepository, sprinter, 53.9023, 27.5619, 148320, 52);
            seedTelemetry(telemetryRepository, transit, 53.8750, 27.6300, 93400, 61);
            seedTelemetry(telemetryRepository, caddy, 53.9200, 27.4800, 187510, 15);

            fuelRepository.save(fuel(sprinter, ivan, card1, 58.4, 226.30, "АЗС №12 Минск", 148210));
            fuelRepository.save(fuel(sprinter, ivan, card1, 64.0, 249.60, "АЗС №18 Борисов", 148640));
            fuelRepository.save(fuel(transit, olga, card2, 71.2, 277.68, "АЗС №5 МКАД", 93320));

            MaintenanceTask task = new MaintenanceTask();
            task.setVehicle(caddy);
            task.setTitle("Замена масла и фильтров");
            task.setDueAt(Instant.now().plus(2, ChronoUnit.DAYS));
            task.setOdometerDue(BigDecimal.valueOf(187500));
            task.setCost(BigDecimal.valueOf(310));
            task.setStatus(MaintenanceStatus.PLANNED);
            task.setDescription("Плановое ТО после 187 500 км");
            maintenanceRepository.save(task);

            Alert alert = new Alert();
            alert.setVehicle(caddy);
            alert.setType(AlertType.MAINTENANCE_DUE);
            alert.setSeverity(AlertSeverity.WARNING);
            alert.setMessage("Автомобиль приближается к плановому ТО");
            alertRepository.save(alert);
        };
    }

    private void createUser(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder encoder,
                            String email, String fullName, String password, RoleName roleName) {
        User user = new User();
        user.setEmail(email);
        user.setFullName(fullName);
        user.setPasswordHash(encoder.encode(password));
        user.setActive(true);
        user.setRole(roleRepository.findByName(roleName).orElseThrow());
        userRepository.save(user);
    }

    private Driver driver(String name, String license, String phone, DriverStatus status) {
        Driver driver = new Driver();
        driver.setFullName(name);
        driver.setLicenseNumber(license);
        driver.setPhone(phone);
        driver.setStatus(status);
        return driver;
    }

    private Vehicle vehicle(String plate, String vin, String model, int year, FuelType fuelType,
                            double tank, double consumption, double odo, VehicleStatus status, Driver driver) {
        Vehicle vehicle = new Vehicle();
        vehicle.setPlateNumber(plate);
        vehicle.setVin(vin);
        vehicle.setModel(model);
        vehicle.setManufactureYear(year);
        vehicle.setFuelType(fuelType);
        vehicle.setTankCapacityLiters(BigDecimal.valueOf(tank));
        vehicle.setAverageConsumptionPer100km(BigDecimal.valueOf(consumption));
        vehicle.setOdometerKm(BigDecimal.valueOf(odo));
        vehicle.setStatus(status);
        vehicle.setAssignedDriver(driver);
        return vehicle;
    }

    private TelematicsDevice device(String imei, String provider, Vehicle vehicle) {
        TelematicsDevice device = new TelematicsDevice();
        device.setImei(imei);
        device.setProvider(provider);
        device.setVehicle(vehicle);
        device.setActive(true);
        device.setInstalledAt(Instant.now().minus(180, ChronoUnit.DAYS));
        return device;
    }

    private FuelCard fuelCard(String number, String provider, double limit, Vehicle vehicle) {
        FuelCard card = new FuelCard();
        card.setCardNumber(number);
        card.setProvider(provider);
        card.setLimitPerMonth(BigDecimal.valueOf(limit));
        card.setVehicle(vehicle);
        card.setActive(true);
        return card;
    }

    private FuelTransaction fuel(Vehicle vehicle, Driver driver, FuelCard card, double liters, double amount, String station, double odo) {
        FuelTransaction tx = new FuelTransaction();
        tx.setVehicle(vehicle);
        tx.setDriver(driver);
        tx.setFuelCard(card);
        tx.setTransactionTime(Instant.now().minus(5, ChronoUnit.DAYS));
        tx.setLiters(BigDecimal.valueOf(liters));
        tx.setAmount(BigDecimal.valueOf(amount));
        tx.setStationName(station);
        tx.setOdometerKm(BigDecimal.valueOf(odo));
        return tx;
    }

    private void seedTelemetry(TelemetryRecordRepository telemetryRepository, Vehicle vehicle,
                               double lat, double lon, double odometer, double fuel) {
        List<Integer> offsets = List.of(40, 30, 20, 10, 0);
        for (Integer minutes : offsets) {
            TelemetryRecord record = new TelemetryRecord();
            record.setVehicle(vehicle);
            record.setRecordedAt(Instant.now().minus(minutes, ChronoUnit.MINUTES));
            record.setLatitude(BigDecimal.valueOf(lat + minutes * 0.0001));
            record.setLongitude(BigDecimal.valueOf(lon + minutes * 0.0001));
            record.setSpeedKmh(BigDecimal.valueOf(minutes == 0 ? 72 : 48 + minutes));
            record.setOdometerKm(BigDecimal.valueOf(odometer + (40 - minutes) * 1.15));
            record.setFuelLevelLiters(BigDecimal.valueOf(fuel - (40 - minutes) * 0.09));
            record.setEngineOn(true);
            record.setExternalTempC(BigDecimal.valueOf(12.5));
            telemetryRepository.save(record);
        }
    }
}
