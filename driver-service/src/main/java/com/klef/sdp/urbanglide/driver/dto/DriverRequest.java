package com.klef.sdp.urbanglide.driver.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DriverRequest {

    @NotBlank
    private String name;

    @NotBlank
    private String vehicleDetails;

    private boolean availability = true;

    private Double latitude;

    private Double longitude;
}
