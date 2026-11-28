package com.klef.sdp.urbanglide.payment.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRequest {

    @NotNull
    private Long rideId;

    private Long userId;

    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal amount;
}
