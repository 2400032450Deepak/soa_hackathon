package com.klef.sdp.urbanglide.ride.client;

import com.klef.sdp.urbanglide.ride.dto.PaymentRequest;
import com.klef.sdp.urbanglide.ride.dto.PaymentResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Fallback for PaymentClient — invoked when the Payment Service is unreachable
 * or its circuit breaker is open.
 *
 * Returns a PaymentResponse with status "PENDING" so the ride is still marked
 * COMPLETED and the payment can be retried asynchronously rather than leaving
 * the ride stuck.
 */
@Component
public class PaymentClientFallback implements PaymentClient
{
    private static final Logger log = LoggerFactory.getLogger(PaymentClientFallback.class);

    @Override
    public PaymentResponse processPayment(PaymentRequest request)
    {
        log.warn("[CircuitBreaker] Payment service unavailable for ride {} — marking payment as PENDING",
                request.getRideId());

        PaymentResponse fallback = new PaymentResponse();
        fallback.setPaymentId(null);          // not yet assigned
        fallback.setRideId(request.getRideId());
        fallback.setAmount(request.getAmount());
        fallback.setStatus("PENDING");        // will be retried later
        return fallback;
    }
}
