package com.klef.sdp.urbanglide.ride.service;

import com.klef.sdp.urbanglide.ride.client.DriverClient;
import com.klef.sdp.urbanglide.ride.client.PaymentClient;
import com.klef.sdp.urbanglide.ride.dto.*;
import com.klef.sdp.urbanglide.ride.entity.Ride;
import com.klef.sdp.urbanglide.ride.repository.RideRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class RideServiceImpl implements RideService {

    private final RideRepository rideRepository;
    private final DriverClient driverClient;
    private final PaymentClient paymentClient;

    public RideServiceImpl(RideRepository rideRepository,
                            DriverClient driverClient,
                            PaymentClient paymentClient) {
        this.rideRepository = rideRepository;
        this.driverClient = driverClient;
        this.paymentClient = paymentClient;
    }

    @Override
    public RideResponse createRide(RideRequest request) {

        Ride ride = new Ride();
        ride.setUserId(request.getUserId());
        ride.setPickupLocation(request.getPickupLocation());
        ride.setDropLocation(request.getDropLocation());
        ride.setStatus("REQUESTED");

        // Driver assignment at booking time
        Long chosenDriverId = request.getDriverIdChoice();

        if (chosenDriverId != null) {
            // User pre-selected a specific driver
            ride.setDriverId(String.valueOf(chosenDriverId));
            ride.setStatus("ACCEPTED");
            // Mark that driver as on-ride
            driverClient.updateOnRideStatus(chosenDriverId, new OnRideRequest(true));
        } else {
            // Auto-assign: pick the first available driver not already on a ride
            List<DriverResponse> availableDrivers = driverClient.getAvailableDrivers();
            if (!availableDrivers.isEmpty()) {
                DriverResponse driver = availableDrivers.get(0);
                ride.setDriverId(String.valueOf(driver.getDriverId()));
                ride.setStatus("ACCEPTED");
                // Mark that driver as on-ride
                driverClient.updateOnRideStatus(driver.getDriverId(), new OnRideRequest(true));
            }
            // If no drivers available, ride stays in REQUESTED status with no driver assigned
        }

        Ride savedRide = rideRepository.save(ride);
        return mapToResponse(savedRide);
    }

    @Override
    public RideResponse getRideById(Long rideId) {

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() ->
                        new RuntimeException("Ride not found with id: " + rideId));

        return mapToResponse(ride);
    }

    @Override
    public List<RideResponse> getAllRides() {
        return rideRepository.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<RideResponse> getRidesByUserId(String userId) {
        return rideRepository.findByUserId(userId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<RideResponse> getRidesByDriverId(String driverId) {
        return rideRepository.findByDriverId(driverId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public RideResponse updateRideStatus(Long rideId, RideStatusRequest request) {

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() ->
                        new RuntimeException("Ride not found with id: " + rideId));

        ride.setStatus(request.getStatus());

        Ride updatedRide = rideRepository.save(ride);
        return mapToResponse(updatedRide);
    }

    @Override
    public RideResponse cancelRide(Long rideId) {

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() ->
                        new RuntimeException("Ride not found with id: " + rideId));

        ride.setStatus("CANCELLED");
        Ride cancelledRide = rideRepository.save(ride);

        // Free the assigned driver so they can take another ride
        if (cancelledRide.getDriverId() != null) {
            driverClient.updateOnRideStatus(
                    Long.valueOf(cancelledRide.getDriverId()),
                    new OnRideRequest(false)
            );
        }

        return mapToResponse(cancelledRide);
    }

    // ---- Real Ride -> Driver Feign call (manual assign-driver endpoint) ----
    @Override
    public RideResponse assignDriver(Long rideId) {

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() ->
                        new RuntimeException("Ride not found with id: " + rideId));

        // Feign call #1: get available drivers from Driver Service via Eureka
        List<DriverResponse> availableDrivers = driverClient.getAvailableDrivers();

        if (availableDrivers.isEmpty()) {
            throw new RuntimeException("No available drivers right now");
        }

        DriverResponse chosenDriver = availableDrivers.get(0);

        // Feign call #2: mark availability false (legacy) + mark on-ride
        driverClient.updateAvailability(
                chosenDriver.getDriverId(),
                new AvailabilityRequest(false)
        );
        driverClient.updateOnRideStatus(
                chosenDriver.getDriverId(),
                new OnRideRequest(true)
        );

        ride.setDriverId(String.valueOf(chosenDriver.getDriverId()));
        ride.setStatus("ACCEPTED");

        Ride updatedRide = rideRepository.save(ride);
        return mapToResponse(updatedRide);
    }

    // ---- Real Ride -> Payment Feign call ----
    @Override
    public RideResponse completeRide(Long rideId, BigDecimal fareAmount) {

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() ->
                        new RuntimeException("Ride not found with id: " + rideId));

        ride.setStatus("COMPLETED");
        Ride completedRide = rideRepository.save(ride);

        // Free the assigned driver now that the ride is done
        if (completedRide.getDriverId() != null) {
            driverClient.updateOnRideStatus(
                    Long.valueOf(completedRide.getDriverId()),
                    new OnRideRequest(false)
            );
        }

        // Feign call: Ride Service -> Payment Service, resolved via Eureka
        PaymentResponse payment = paymentClient.processPayment(
                new PaymentRequest(rideId, fareAmount)
        );

        RideResponse response = mapToResponse(completedRide);
        response.setPaymentStatus(payment.getStatus());

        return response;
    }


    private RideResponse mapToResponse(Ride ride) {

        RideResponse response = new RideResponse();
        response.setRideId(ride.getRideId());
        response.setUserId(ride.getUserId());
        response.setDriverId(ride.getDriverId());
        response.setPickupLocation(ride.getPickupLocation());
        response.setDropLocation(ride.getDropLocation());
        response.setStatus(ride.getStatus());

        return response;
    }
}
