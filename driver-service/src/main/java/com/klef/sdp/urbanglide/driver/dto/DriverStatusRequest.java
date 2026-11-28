package com.klef.sdp.urbanglide.driver.dto;

import com.klef.sdp.urbanglide.driver.entity.DriverStatus;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DriverStatusRequest {

    private DriverStatus status;
}
