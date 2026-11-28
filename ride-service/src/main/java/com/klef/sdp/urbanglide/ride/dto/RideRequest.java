package com.klef.sdp.urbanglide.ride.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RideRequest {

    @NotBlank
    private String userId;

    @NotBlank
    private String pickupLocation;

    @NotBlank
    private String dropLocation;

    // Optional — user can pre-select a driver from the available-drivers list
    private Long driverIdChoice;
}
