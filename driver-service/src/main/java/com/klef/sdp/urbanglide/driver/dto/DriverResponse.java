package com.klef.sdp.urbanglide.driver.dto;

import com.klef.sdp.urbanglide.driver.entity.DriverStatus;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DriverResponse {

    private Long driverId;
    private String name;
    private String vehicleDetails;
    private boolean availability;
    private Double latitude;
    private Double longitude;
    private boolean onRide;
    private DriverStatus status;
}
