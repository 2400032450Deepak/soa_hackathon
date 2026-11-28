package com.klef.sdp.urbanglide.ride.service;

import com.klef.sdp.urbanglide.ride.dto.RideRequest;
import com.klef.sdp.urbanglide.ride.dto.RideResponse;
import com.klef.sdp.urbanglide.ride.dto.RideStatusRequest;

import java.math.BigDecimal;
import java.util.List;

public interface RideService {

    RideResponse createRide(RideRequest request);

    RideResponse getRideById(Long rideId);

    List<RideResponse> getAllRides();

    List<RideResponse> getRidesByUserId(String userId);

    List<RideResponse> getRidesByDriverId(String driverId);

    RideResponse updateRideStatus(Long rideId, RideStatusRequest request);

    RideResponse cancelRide(Long rideId);

    RideResponse assignDriver(Long rideId);

    RideResponse completeRide(Long rideId, BigDecimal fareAmount);
}
