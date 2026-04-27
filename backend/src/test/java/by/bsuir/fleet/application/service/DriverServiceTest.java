package by.bsuir.fleet.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import by.bsuir.fleet.domain.entity.Driver;
import by.bsuir.fleet.domain.enums.DriverStatus;
import by.bsuir.fleet.infrastructure.persistence.DriverRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DriverServiceTest {
    @Mock
    private DriverRepository driverRepository;
    @InjectMocks
    private DriverService driverService;

    @Test
    void deleteBlocksDriverInsteadOfRemovingHistory() {
        Driver driver = new Driver();
        driver.setId(7L);
        driver.setStatus(DriverStatus.AVAILABLE);
        when(driverRepository.findById(7L)).thenReturn(Optional.of(driver));

        driverService.delete(7L);

        assertEquals(DriverStatus.BLOCKED, driver.getStatus());
        verify(driverRepository).save(driver);
    }
}
