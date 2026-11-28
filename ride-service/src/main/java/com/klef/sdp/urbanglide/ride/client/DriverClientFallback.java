package com.klef.sdp.urbanglide.ride.client;

import com.klef.sdp.urbanglide.ride.dto.AvailabilityRequest;
import com.klef.sdp.urbanglide.ride.dto.DriverResponse;
import com.klef.sdp.urbanglide.ride.dto.OnRideRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * Fallback for DriverClient — invoked when the Driver Service is unreachable
 * or its circuit breaker is open.
 *
 * - getAvailableDrivers → returns empty list so ride creation falls through to
 *   "no drivers available" status rather than throwing an exception.
 * - updateAvailability / updateOnRideStatus → throw a descriptive exception so
 *   the caller knows the operation could not be completed (those mutations should
 *   NOT silently succeed with stale data).
 */
@Component
public class DriverClientFallback implements DriverClient
{
    private static final Logger log = LoggerFactory.getLogger(DriverClientFallback.class);

    @Override
    public List<DriverResponse> getAvailableDrivers()
    {
        log.warn("[CircuitBreaker] Driver service unavailable — returning empty driver list");
        return Collections.emptyList();
    }

    @Override
    public DriverResponse updateAvailability(Long driverId, AvailabilityRequest request)
    {
        log.error("[CircuitBreaker] Driver service unavailable — cannot update availability for driver {}", driverId);
        throw new RuntimeException("Driver service is currently unavailable. Please try again later.");
    }

    @Override
    public DriverResponse updateOnRideStatus(Long driverId, OnRideRequest request)
    {
        log.error("[CircuitBreaker] Driver service unavailable — cannot update on-ride status for driver {}", driverId);
        throw new RuntimeException("Driver service is currently unavailable. Please try again later.");
    }
}
