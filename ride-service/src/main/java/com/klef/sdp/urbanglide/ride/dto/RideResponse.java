package com.klef.sdp.urbanglide.ride.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RideResponse {

    private Long rideId;
    private String userId;
    private String driverId;
    private String pickupLocation;
    private String dropLocation;
    private String status;
    private String paymentStatus;
}
