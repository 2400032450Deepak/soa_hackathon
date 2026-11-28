package com.klef.sdp.urbanglide.ride.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RideStatusRequest {

    @NotBlank
    private String status;
}
