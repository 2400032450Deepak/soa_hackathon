package com.klef.sdp.urbanglide.ride.controller;

import com.klef.sdp.urbanglide.ride.dto.RideRequest;
import com.klef.sdp.urbanglide.ride.dto.RideResponse;
import com.klef.sdp.urbanglide.ride.dto.RideStatusRequest;
import com.klef.sdp.urbanglide.ride.service.RideService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/rides")
public class RideController {

    private final RideService rideService;

    public RideController(RideService rideService) {
        this.rideService = rideService;
    }

    // POST /api/rides
    @PostMapping
    public ResponseEntity<RideResponse> createRide(
            @Valid @RequestBody RideRequest request) {

        RideResponse response = rideService.createRide(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET /api/rides/{rideId}
    @GetMapping("/{rideId}")
    public ResponseEntity<RideResponse> getRide(
            @PathVariable Long rideId) {

        return ResponseEntity.ok(rideService.getRideById(rideId));
    }

    // GET /api/rides — admin view of all rides
    @GetMapping
    public ResponseEntity<List<RideResponse>> getAllRides() {
        return ResponseEntity.ok(rideService.getAllRides());
    }

    // GET /api/rides/user/{userId}
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<RideResponse>> getRidesByUser(
            @PathVariable String userId) {

        return ResponseEntity.ok(rideService.getRidesByUserId(userId));
    }

    // GET /api/rides/driver/{driverId}
    @GetMapping("/driver/{driverId}")
    public ResponseEntity<List<RideResponse>> getRidesByDriver(
            @PathVariable String driverId) {

        return ResponseEntity.ok(rideService.getRidesByDriverId(driverId));
    }

    // PUT /api/rides/{rideId}/status
    @PutMapping("/{rideId}/status")
    public ResponseEntity<RideResponse> updateRideStatus(
            @PathVariable Long rideId,
            @Valid @RequestBody RideStatusRequest request) {

        return ResponseEntity.ok(
                rideService.updateRideStatus(rideId, request)
        );
    }

    // PUT /api/rides/{rideId}/cancel
    @PutMapping("/{rideId}/cancel")
    public ResponseEntity<RideResponse> cancelRide(
            @PathVariable Long rideId) {

        return ResponseEntity.ok(
                rideService.cancelRide(rideId)
        );
    }

    // PUT /api/rides/{rideId}/assign-driver
    // Real Ride -> Driver Feign call happens inside rideService.assignDriver()
    @PutMapping("/{rideId}/assign-driver")
    public ResponseEntity<RideResponse> assignDriver(
            @PathVariable Long rideId) {

        return ResponseEntity.ok(
                rideService.assignDriver(rideId)
        );
    }

    // PUT /api/rides/{rideId}/complete
    // Real Ride -> Payment Feign call happens inside rideService.completeRide()
    @PutMapping("/{rideId}/complete")
    public ResponseEntity<RideResponse> completeRide(
            @PathVariable Long rideId,
            @RequestParam BigDecimal amount) {

        return ResponseEntity.ok(
                rideService.completeRide(rideId, amount)
        );
    }
}
