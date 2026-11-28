package com.klef.sdp.urbanglide.driver;

import com.klef.sdp.urbanglide.driver.client.RideClient;
import com.klef.sdp.urbanglide.driver.dto.DriverProfileRequest;
import com.klef.sdp.urbanglide.driver.dto.DriverRequest;
import com.klef.sdp.urbanglide.driver.dto.DriverResponse;
import com.klef.sdp.urbanglide.driver.dto.DriverStatusRequest;
import com.klef.sdp.urbanglide.driver.dto.LocationRequest;
import com.klef.sdp.urbanglide.driver.dto.RideResponse;
import com.klef.sdp.urbanglide.driver.entity.Driver;
import com.klef.sdp.urbanglide.driver.entity.DriverStatus;
import com.klef.sdp.urbanglide.driver.repository.DriverRepository;
import com.klef.sdp.urbanglide.driver.service.DriverServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DriverServiceImplTest {

    @Mock
    private DriverRepository driverRepository;

    @Mock
    private RideClient rideClient;

    @InjectMocks
    private DriverServiceImpl driverService;

    // ── createDriver ──────────────────────────────────────────────────────

    @Test
    void createDriver_savesAndReturnsResponseWithCorrectName() {
        DriverRequest req = new DriverRequest("John", "Toyota Prius", true, 12.9, 77.6);
        Driver saved = buildDriver(1L, "John", "Toyota Prius");
        when(driverRepository.save(any(Driver.class))).thenReturn(saved);

        DriverResponse response = driverService.createDriver(req);

        assertEquals("John", response.getName());
        verify(driverRepository).save(any(Driver.class));
    }

    // ── getAllDrivers ──────────────────────────────────────────────────────

    @Test
    void getAllDrivers_returnsTwoDrivers() {
        Driver d1 = buildDriver(1L, "Alice", "Car A");
        Driver d2 = buildDriver(2L, "Bob", "Car B");
        when(driverRepository.findAll()).thenReturn(Arrays.asList(d1, d2));

        List<DriverResponse> result = driverService.getAllDrivers();

        assertEquals(2, result.size());
    }

    // ── getDriverById ─────────────────────────────────────────────────────

    @Test
    void getDriverById_found_returnsCorrectDriverId() {
        Driver driver = buildDriver(1L, "Jane", "Honda Civic");
        when(driverRepository.findById(1L)).thenReturn(Optional.of(driver));

        DriverResponse response = driverService.getDriverById(1L);

        assertEquals(1L, response.getDriverId());
    }

    @Test
    void getDriverById_notFound_throwsRuntimeException() {
        when(driverRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> driverService.getDriverById(99L));
    }

    // ── updateStatus ──────────────────────────────────────────────────────

    @Test
    void updateStatus_found_returnsUpdatedStatus() {
        Driver driver = buildDriver(1L, "Mike", "Sedan");
        Driver saved = buildDriver(1L, "Mike", "Sedan");
        saved.setStatus(DriverStatus.AVAILABLE);

        when(driverRepository.findById(1L)).thenReturn(Optional.of(driver));
        when(driverRepository.save(driver)).thenReturn(saved);

        DriverStatusRequest req = new DriverStatusRequest(DriverStatus.AVAILABLE);
        DriverResponse response = driverService.updateStatus(1L, req);

        assertEquals(DriverStatus.AVAILABLE, response.getStatus());
    }

    @Test
    void updateStatus_notFound_throwsRuntimeException() {
        when(driverRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> driverService.updateStatus(99L, new DriverStatusRequest(DriverStatus.AVAILABLE)));
    }

    // ── updateLocation ────────────────────────────────────────────────────

    @Test
    void updateLocation_found_returnsUpdatedCoordinates() {
        Driver driver = buildDriver(1L, "Sara", "SUV");
        Driver saved = buildDriver(1L, "Sara", "SUV");
        saved.setLatitude(15.0);
        saved.setLongitude(80.0);

        when(driverRepository.findById(1L)).thenReturn(Optional.of(driver));
        when(driverRepository.save(driver)).thenReturn(saved);

        LocationRequest req = new LocationRequest(15.0, 80.0);
        DriverResponse response = driverService.updateLocation(1L, req);

        assertEquals(15.0, response.getLatitude());
        assertEquals(80.0, response.getLongitude());
    }

    @Test
    void updateLocation_notFound_throwsRuntimeException() {
        when(driverRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> driverService.updateLocation(99L, new LocationRequest(0.0, 0.0)));
    }

    // ── updateProfile ─────────────────────────────────────────────────────

    @Test
    void updateProfile_found_returnsUpdatedName() {
        Driver driver = buildDriver(1L, "Old Name", "Old Vehicle");
        Driver saved = buildDriver(1L, "New Name", "New Vehicle");

        when(driverRepository.findById(1L)).thenReturn(Optional.of(driver));
        when(driverRepository.save(driver)).thenReturn(saved);

        DriverProfileRequest req = new DriverProfileRequest("New Name", "New Vehicle");
        DriverResponse response = driverService.updateProfile(1L, req);

        assertEquals("New Name", response.getName());
    }

    @Test
    void updateProfile_notFound_throwsRuntimeException() {
        when(driverRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> driverService.updateProfile(99L, new DriverProfileRequest("X", "Y")));
    }

    // ── getRideHistory ────────────────────────────────────────────────────

    @Test
    void getRideHistory_found_returnsRideList() {
        Driver driver = buildDriver(1L, "Tom", "Bike");
        RideResponse ride = new RideResponse(10L, "user1", "1", "A", "B", "COMPLETED", "PAID");

        when(driverRepository.findById(1L)).thenReturn(Optional.of(driver));
        when(rideClient.getRidesByDriver(1L)).thenReturn(List.of(ride));

        List<RideResponse> result = driverService.getRideHistory(1L);

        assertEquals(1, result.size());
        verify(rideClient).getRidesByDriver(1L);
    }

    @Test
    void getRideHistory_driverNotFound_throwsRuntimeException_withoutCallingRideClient() {
        when(driverRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> driverService.getRideHistory(99L));
        verifyNoInteractions(rideClient);
    }

    // ── helper ────────────────────────────────────────────────────────────

    private Driver buildDriver(Long id, String name, String vehicle) {
        Driver d = new Driver();
        d.setDriverId(id);
        d.setName(name);
        d.setVehicleDetails(vehicle);
        d.setAvailability(true);
        d.setStatus(DriverStatus.OFFLINE);
        return d;
    }
}
