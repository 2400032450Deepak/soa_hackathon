package com.klef.sdp.urbanglide.ride.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRequest {

    private Long rideId;
    private BigDecimal amount;
}
