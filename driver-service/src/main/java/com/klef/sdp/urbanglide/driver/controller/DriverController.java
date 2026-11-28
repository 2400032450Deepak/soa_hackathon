package com.klef.sdp.urbanglide.driver.controller;

import com.klef.sdp.urbanglide.driver.dto.AvailabilityRequest;
import com.klef.sdp.urbanglide.driver.dto.DriverProfileRequest;
import com.klef.sdp.urbanglide.driver.dto.DriverRequest;
import com.klef.sdp.urbanglide.driver.dto.DriverResponse;
import com.klef.sdp.urbanglide.driver.dto.DriverStatusRequest;
import com.klef.sdp.urbanglide.driver.dto.LocationRequest;
import com.klef.sdp.urbanglide.driver.dto.OnRideRequest;
import com.klef.sdp.urbanglide.driver.dto.RideResponse;
import com.klef.sdp.urbanglide.driver.service.DriverService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/drivers")
public class DriverController {

    private final DriverService driverService;

    public DriverController(DriverService driverService) {
        this.driverService = driverService;
    }

    // POST /api/drivers
    @PostMapping
    public ResponseEntity<DriverResponse> createDriver(
            @Valid @RequestBody DriverRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(driverService.createDriver(request));
    }

    // GET /api/drivers
    @GetMapping
    public ResponseEntity<List<DriverResponse>> getAllDrivers() {
        return ResponseEntity.ok(driverService.getAllDrivers());
    }

    // GET /api/drivers/{driverId}
    @GetMapping("/{driverId}")
    public ResponseEntity<DriverResponse> getDriver(
            @PathVariable Long driverId) {
        return ResponseEntity.ok(driverService.getDriverById(driverId));
    }

    // GET /api/drivers/nearby
    @GetMapping("/nearby")
    public ResponseEntity<List<DriverResponse>> getNearbyDrivers(
            @RequestParam Double lat,
            @RequestParam Double lng,
            @RequestParam(defaultValue = "10.0") Double radius) {
        return ResponseEntity.ok(driverService.getNearbyAvailableDrivers(lat, lng, radius));
    }

    // GET /api/drivers/available
    @GetMapping("/available")
    public ResponseEntity<List<DriverResponse>> getAvailableDrivers() {
        return ResponseEntity.ok(driverService.getAvailableDrivers());
    }

    // GET /api/drivers/{driverId}/rides
    @GetMapping("/{driverId}/rides")
    public ResponseEntity<List<RideResponse>> getRideHistory(
            @PathVariable Long driverId) {
        return ResponseEntity.ok(driverService.getRideHistory(driverId));
    }

    // PATCH /api/drivers/{driverId}/status
    @PatchMapping("/{driverId}/status")
    public ResponseEntity<DriverResponse> updateStatus(
            @PathVariable Long driverId,
            @RequestBody DriverStatusRequest request) {
        return ResponseEntity.ok(driverService.updateStatus(driverId, request));
    }

    // PUT /api/drivers/{driverId}/location
    @PutMapping("/{driverId}/location")
    public ResponseEntity<DriverResponse> updateLocation(
            @PathVariable Long driverId,
            @RequestBody LocationRequest request) {
        return ResponseEntity.ok(driverService.updateLocation(driverId, request));
    }

    // PUT /api/drivers/{driverId}/profile
    @PutMapping("/{driverId}/profile")
    public ResponseEntity<DriverResponse> updateProfile(
            @PathVariable Long driverId,
            @RequestBody DriverProfileRequest request) {
        return ResponseEntity.ok(driverService.updateProfile(driverId, request));
    }

    // PUT /api/drivers/{driverId}/availability  (called by ride-service)
    @PutMapping("/{driverId}/availability")
    public ResponseEntity<DriverResponse> updateAvailability(
            @PathVariable Long driverId,
            @RequestBody AvailabilityRequest request) {
        return ResponseEntity.ok(driverService.updateAvailability(driverId, request));
    }

    // PUT /api/drivers/{driverId}/on-ride  (called by ride-service)
    @PutMapping("/{driverId}/on-ride")
    public ResponseEntity<DriverResponse> updateOnRideStatus(
            @PathVariable Long driverId,
            @RequestBody OnRideRequest request) {
        return ResponseEntity.ok(driverService.updateOnRideStatus(driverId, request));
    }
}
