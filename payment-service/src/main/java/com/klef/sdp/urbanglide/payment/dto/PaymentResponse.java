package com.klef.sdp.urbanglide.payment.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {

    private Long paymentId;
    private Long rideId;
    private Long userId;
    private BigDecimal amount;
    private String status;
}
