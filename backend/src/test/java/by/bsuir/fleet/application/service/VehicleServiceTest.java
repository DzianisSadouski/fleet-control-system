package by.bsuir.fleet.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import by.bsuir.fleet.domain.entity.Vehicle;
import by.bsuir.fleet.domain.enums.VehicleStatus;
import by.bsuir.fleet.infrastructure.persistence.DriverRepository;
import by.bsuir.fleet.infrastructure.persistence.VehicleRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class VehicleServiceTest {
    @Mock
    private VehicleRepository vehicleRepository;
    @Mock
    private DriverRepository driverRepository;
    @InjectMocks
    private VehicleService vehicleService;

    @Test
    void deleteDecommissionsVehicleInsteadOfPhysicalDelete() {
        Vehicle vehicle = new Vehicle();
        vehicle.setId(3L);
        vehicle.setStatus(VehicleStatus.ACTIVE);
        when(vehicleRepository.findById(3L)).thenReturn(Optional.of(vehicle));

        vehicleService.delete(3L);

        assertEquals(VehicleStatus.DECOMMISSIONED, vehicle.getStatus());
        verify(vehicleRepository).save(vehicle);
    }
}
