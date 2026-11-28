package com.klef.sdp.urbanglide.ride.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {

    private Long paymentId;
    private Long rideId;
    private BigDecimal amount;
    private String status;
}
