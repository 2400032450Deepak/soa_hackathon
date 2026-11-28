package com.klef.sdp.urbanglide.ride;

import com.klef.sdp.urbanglide.ride.client.DriverClient;
import com.klef.sdp.urbanglide.ride.client.PaymentClient;
import com.klef.sdp.urbanglide.ride.dto.*;
import com.klef.sdp.urbanglide.ride.entity.Ride;
import com.klef.sdp.urbanglide.ride.repository.RideRepository;
import com.klef.sdp.urbanglide.ride.service.RideServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * JUnit 5 unit tests for RideServiceImpl.
 * Replaces the old @SpringBootTest contextLoads test.
 * All dependencies are mocked — no Spring context or DB required.
 *
 * Note: DriverClient.updateOnRideStatus returns DriverResponse (not void),
 * so we stub it with thenReturn rather than doNothing.
 */
@ExtendWith(MockitoExtension.class)
class RideServiceApplicationTests {

    @Mock
    private RideRepository rideRepository;

    @Mock
    private DriverClient driverClient;

    @Mock
    private PaymentClient paymentClient;

    @InjectMocks
    private RideServiceImpl rideService;

    // ── createRide: no drivers available → status stays REQUESTED ──────────

    @Test
    void createRide_noDriversAvailable_statusIsRequested() {
        when(driverClient.getAvailableDrivers()).thenReturn(Collections.emptyList());

        Ride saved = buildRide(1L, "user1", null, "REQUESTED");
        when(rideRepository.save(any(Ride.class))).thenReturn(saved);

        RideRequest req = new RideRequest("user1", "A St", "B St", null);
        RideResponse response = rideService.createRide(req);

        assertEquals("REQUESTED", response.getStatus());
        assertNull(response.getDriverId());
    }

    // ── createRide: driver auto-assigned → status ACCEPTED ─────────────────

    @Test
    void createRide_driverAutoAssigned_statusIsAccepted() {
        DriverResponse driver = buildDriver(10L);
        when(driverClient.getAvailableDrivers()).thenReturn(List.of(driver));
        when(driverClient.updateOnRideStatus(eq(10L), any())).thenReturn(driver);

        Ride saved = buildRide(1L, "user1", "10", "ACCEPTED");
        when(rideRepository.save(any(Ride.class))).thenReturn(saved);

        RideRequest req = new RideRequest("user1", "A St", "B St", null);
        RideResponse response = rideService.createRide(req);

        assertEquals("ACCEPTED", response.getStatus());
        verify(driverClient).updateOnRideStatus(eq(10L), any());
    }

    // ── createRide: user pre-selects driver ────────────────────────────────

    @Test
    void createRide_withDriverChoice_usesChosenDriver() {
        DriverResponse driver = buildDriver(5L);
        when(driverClient.updateOnRideStatus(eq(5L), any())).thenReturn(driver);

        Ride saved = buildRide(2L, "user2", "5", "ACCEPTED");
        when(rideRepository.save(any(Ride.class))).thenReturn(saved);

        RideRequest req = new RideRequest("user2", "C St", "D St", 5L);
        RideResponse response = rideService.createRide(req);

        assertEquals("ACCEPTED", response.getStatus());
        assertEquals("5", response.getDriverId());
        verify(driverClient).updateOnRideStatus(eq(5L), any());
    }

    // ── getRideById: found ──────────────────────────────────────────────────

    @Test
    void getRideById_found_returnsResponse() {
        when(rideRepository.findById(1L))
                .thenReturn(Optional.of(buildRide(1L, "user1", "10", "ACCEPTED")));

        RideResponse response = rideService.getRideById(1L);

        assertEquals(1L, response.getRideId());
        assertEquals("ACCEPTED", response.getStatus());
    }

    // ── getRideById: not found ──────────────────────────────────────────────

    @Test
    void getRideById_notFound_throwsRuntimeException() {
        when(rideRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> rideService.getRideById(99L));
        assertTrue(ex.getMessage().contains("99"));
    }

    // ── updateRideStatus ────────────────────────────────────────────────────

    @Test
    void updateRideStatus_updatesAndReturnsNewStatus() {
        Ride ride = buildRide(1L, "user1", null, "REQUESTED");
        when(rideRepository.findById(1L)).thenReturn(Optional.of(ride));

        Ride updated = buildRide(1L, "user1", null, "ACCEPTED");
        when(rideRepository.save(ride)).thenReturn(updated);

        RideStatusRequest statusReq = new RideStatusRequest("ACCEPTED");
        RideResponse response = rideService.updateRideStatus(1L, statusReq);

        assertEquals("ACCEPTED", response.getStatus());
    }

    // ── cancelRide ─────────────────────────────────────────────────────────

    @Test
    void cancelRide_setsStatusCancelled_andFreesDriver() {
        Ride ride = buildRide(1L, "user1", "7", "ACCEPTED");
        when(rideRepository.findById(1L)).thenReturn(Optional.of(ride));

        Ride cancelled = buildRide(1L, "user1", "7", "CANCELLED");
        when(rideRepository.save(ride)).thenReturn(cancelled);
        when(driverClient.updateOnRideStatus(eq(7L), any())).thenReturn(buildDriver(7L));

        RideResponse response = rideService.cancelRide(1L);

        assertEquals("CANCELLED", response.getStatus());
        verify(driverClient).updateOnRideStatus(eq(7L), any());
    }

    // ── completeRide ────────────────────────────────────────────────────────

    @Test
    void completeRide_setsStatusCompleted_andProcessesPayment() {
        Ride ride = buildRide(1L, "user1", "3", "ACCEPTED");
        when(rideRepository.findById(1L)).thenReturn(Optional.of(ride));

        Ride completed = buildRide(1L, "user1", "3", "COMPLETED");
        when(rideRepository.save(ride)).thenReturn(completed);
        when(driverClient.updateOnRideStatus(eq(3L), any())).thenReturn(buildDriver(3L));

        PaymentResponse paymentResp = new PaymentResponse(100L, 1L,
                BigDecimal.valueOf(50.00), "SUCCESS");
        when(paymentClient.processPayment(any())).thenReturn(paymentResp);

        RideResponse response = rideService.completeRide(1L, BigDecimal.valueOf(50.00));

        assertEquals("COMPLETED", response.getStatus());
        assertEquals("SUCCESS", response.getPaymentStatus());
        verify(paymentClient).processPayment(any());
    }

    // ── assignDriver ────────────────────────────────────────────────────────

    @Test
    void assignDriver_noDriversAvailable_throwsRuntimeException() {
        Ride ride = buildRide(1L, "user1", null, "REQUESTED");
        when(rideRepository.findById(1L)).thenReturn(Optional.of(ride));
        when(driverClient.getAvailableDrivers()).thenReturn(Collections.emptyList());

        assertThrows(RuntimeException.class, () -> rideService.assignDriver(1L));
    }

    // ── getAllRides ─────────────────────────────────────────────────────────

    @Test
    void getAllRides_returnsList() {
        when(rideRepository.findAll())
                .thenReturn(List.of(
                        buildRide(1L, "user1", "10", "ACCEPTED"),
                        buildRide(2L, "user2", "11", "REQUESTED")));

        List<RideResponse> result = rideService.getAllRides();

        assertEquals(2, result.size());
    }

    // ── getRidesByUserId ────────────────────────────────────────────────────

    @Test
    void getRidesByUserId_returnsList() {
        when(rideRepository.findByUserId("user1"))
                .thenReturn(List.of(buildRide(1L, "user1", "10", "ACCEPTED")));

        List<RideResponse> result = rideService.getRidesByUserId("user1");

        assertEquals(1, result.size());
    }

    // ── getRidesByDriverId ──────────────────────────────────────────────────

    @Test
    void getRidesByDriverId_returnsList() {
        when(rideRepository.findByDriverId("10"))
                .thenReturn(List.of(buildRide(1L, "user1", "10", "ACCEPTED")));

        List<RideResponse> result = rideService.getRidesByDriverId("10");

        assertEquals(1, result.size());
    }

    @Test
    void getRidesByDriverId_empty_returnsEmptyList() {
        when(rideRepository.findByDriverId("99"))
                .thenReturn(Collections.emptyList());

        List<RideResponse> result = rideService.getRidesByDriverId("99");

        assertEquals(0, result.size());
    }

    // ── helpers ─────────────────────────────────────────────────────────────

    private Ride buildRide(Long id, String userId, String driverId, String status) {
        Ride ride = new Ride();
        ride.setRideId(id);
        ride.setUserId(userId);
        ride.setDriverId(driverId);
        ride.setPickupLocation("A St");
        ride.setDropLocation("B St");
        ride.setStatus(status);
        return ride;
    }

    private DriverResponse buildDriver(Long id) {
        DriverResponse dr = new DriverResponse();
        dr.setDriverId(id);
        dr.setName("Driver " + id);
        dr.setAvailability(true);
        dr.setOnRide(false);
        return dr;
    }
}
