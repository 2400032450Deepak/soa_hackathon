package com.klef.sdp.urbanglide.payment.service;

import com.klef.sdp.urbanglide.payment.dto.PaymentRequest;
import com.klef.sdp.urbanglide.payment.dto.PaymentResponse;
import com.klef.sdp.urbanglide.payment.dto.PaymentStatusResponse;

import java.util.List;

public interface PaymentService {

    PaymentResponse processPayment(PaymentRequest request);

    PaymentResponse getPaymentById(Long paymentId);

    PaymentResponse getPaymentByRideId(Long rideId);

    List<PaymentResponse> getPaymentsByUserId(Long userId);

    PaymentStatusResponse getPaymentStatus(Long paymentId);

    PaymentResponse refundPayment(Long paymentId);
}
