package com.klef.sdp.urbanglide.ride.client;

import com.klef.sdp.urbanglide.ride.dto.AvailabilityRequest;
import com.klef.sdp.urbanglide.ride.dto.DriverResponse;
import com.klef.sdp.urbanglide.ride.dto.OnRideRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// "DRIVER-SERVICE" must match driver-service's spring.application.name
// (Eureka registers it upper-cased). Feign resolves this name via Eureka,
// then Spring Cloud LoadBalancer picks a live instance - same mechanism
// the API Gateway uses for its lb:// routes.
@FeignClient(name = "DRIVER-SERVICE", fallback = DriverClientFallback.class)
public interface DriverClient {

    @GetMapping("/api/drivers/available")
    List<DriverResponse> getAvailableDrivers();

    @PutMapping("/api/drivers/{driverId}/availability")
    DriverResponse updateAvailability(
            @PathVariable("driverId") Long driverId,
            @RequestBody AvailabilityRequest request);

    @PutMapping("/api/drivers/{driverId}/on-ride")
    DriverResponse updateOnRideStatus(
            @PathVariable("driverId") Long driverId,
            @RequestBody OnRideRequest request);
}
