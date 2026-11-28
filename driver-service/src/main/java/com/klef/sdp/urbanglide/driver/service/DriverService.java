package com.klef.sdp.urbanglide.driver.service;

import com.klef.sdp.urbanglide.driver.dto.AvailabilityRequest;
import com.klef.sdp.urbanglide.driver.dto.DriverProfileRequest;
import com.klef.sdp.urbanglide.driver.dto.DriverRequest;
import com.klef.sdp.urbanglide.driver.dto.DriverResponse;
import com.klef.sdp.urbanglide.driver.dto.DriverStatusRequest;
import com.klef.sdp.urbanglide.driver.dto.LocationRequest;
import com.klef.sdp.urbanglide.driver.dto.OnRideRequest;
import com.klef.sdp.urbanglide.driver.dto.RideResponse;

import java.util.List;

public interface DriverService {

    DriverResponse createDriver(DriverRequest request);

    DriverResponse getDriverById(Long driverId);

    List<DriverResponse> getAllDrivers();

    List<DriverResponse> getAvailableDrivers();

    List<DriverResponse> getNearbyAvailableDrivers(Double lat, Double lng, Double radiusKm);

    /** Returns ride history for a driver by calling ride-service via Feign. */
    List<RideResponse> getRideHistory(Long driverId);

    DriverResponse updateStatus(Long driverId, DriverStatusRequest request);

    DriverResponse updateLocation(Long driverId, LocationRequest request);

    DriverResponse updateProfile(Long driverId, DriverProfileRequest request);

    DriverResponse updateAvailability(Long driverId, AvailabilityRequest request);

    DriverResponse updateOnRideStatus(Long driverId, OnRideRequest request);
}
