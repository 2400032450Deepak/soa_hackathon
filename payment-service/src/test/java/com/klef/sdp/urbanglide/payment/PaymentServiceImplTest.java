package com.klef.sdp.urbanglide.payment;

import com.klef.sdp.urbanglide.payment.dto.PaymentRequest;
import com.klef.sdp.urbanglide.payment.dto.PaymentResponse;
import com.klef.sdp.urbanglide.payment.dto.PaymentStatusResponse;
import com.klef.sdp.urbanglide.payment.entity.Payment;
import com.klef.sdp.urbanglide.payment.repository.PaymentRepository;
import com.klef.sdp.urbanglide.payment.service.PaymentServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    // ── processPayment ────────────────────────────────────────────────────

    @Test
    void processPayment_success() {
        PaymentRequest req = new PaymentRequest(1L, 2L, new BigDecimal("100.00"));

        Payment saved = buildPayment(1L, 1L, 2L, new BigDecimal("100.00"), "SUCCESS");
        when(paymentRepository.save(any(Payment.class))).thenReturn(saved);

        PaymentResponse response = paymentService.processPayment(req);

        assertEquals("SUCCESS", response.getStatus());
        assertEquals(2L, response.getUserId());
        verify(paymentRepository).save(any(Payment.class));
    }

    // ── getPaymentById ────────────────────────────────────────────────────

    @Test
    void getPaymentById_found() {
        Payment payment = buildPayment(1L, 10L, 2L, new BigDecimal("50.00"), "SUCCESS");
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(payment));

        PaymentResponse response = paymentService.getPaymentById(1L);

        assertEquals(1L, response.getPaymentId());
    }

    @Test
    void getPaymentById_notFound() {
        when(paymentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> paymentService.getPaymentById(99L));
    }

    // ── getPaymentByRideId ────────────────────────────────────────────────

    @Test
    void getPaymentByRideId_found() {
        Payment payment = buildPayment(1L, 1L, 2L, new BigDecimal("80.00"), "SUCCESS");
        when(paymentRepository.findByRideId(1L)).thenReturn(Optional.of(payment));

        PaymentResponse response = paymentService.getPaymentByRideId(1L);

        assertEquals(1L, response.getRideId());
    }

    @Test
    void getPaymentByRideId_notFound() {
        when(paymentRepository.findByRideId(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> paymentService.getPaymentByRideId(99L));
    }

    // ── getPaymentsByUserId ───────────────────────────────────────────────

    @Test
    void getPaymentsByUserId_returnsList() {
        List<Payment> payments = List.of(
                buildPayment(1L, 1L, 2L, new BigDecimal("40.00"), "SUCCESS"),
                buildPayment(2L, 2L, 2L, new BigDecimal("60.00"), "SUCCESS")
        );
        when(paymentRepository.findByUserId(2L)).thenReturn(payments);

        List<PaymentResponse> result = paymentService.getPaymentsByUserId(2L);

        assertEquals(2, result.size());
    }

    @Test
    void getPaymentsByUserId_empty() {
        when(paymentRepository.findByUserId(99L)).thenReturn(Collections.emptyList());

        List<PaymentResponse> result = paymentService.getPaymentsByUserId(99L);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ── getPaymentStatus ──────────────────────────────────────────────────

    @Test
    void getPaymentStatus_found() {
        Payment payment = buildPayment(1L, 1L, 2L, new BigDecimal("100.00"), "SUCCESS");
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(payment));

        PaymentStatusResponse response = paymentService.getPaymentStatus(1L);

        assertEquals("SUCCESS", response.getStatus());
    }

    @Test
    void getPaymentStatus_notFound() {
        when(paymentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> paymentService.getPaymentStatus(99L));
    }

    // ── refundPayment ─────────────────────────────────────────────────────

    @Test
    void refundPayment_success() {
        Payment payment = buildPayment(1L, 1L, 2L, new BigDecimal("100.00"), "SUCCESS");
        Payment refunded = buildPayment(1L, 1L, 2L, new BigDecimal("100.00"), "REFUNDED");

        when(paymentRepository.findById(1L)).thenReturn(Optional.of(payment));
        when(paymentRepository.save(any(Payment.class))).thenReturn(refunded);

        PaymentResponse response = paymentService.refundPayment(1L);

        assertEquals("REFUNDED", response.getStatus());
    }

    @Test
    void refundPayment_notFound() {
        when(paymentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> paymentService.refundPayment(99L));
    }

    // ── helper ────────────────────────────────────────────────────────────

    private Payment buildPayment(Long paymentId, Long rideId, Long userId,
                                  BigDecimal amount, String status) {
        Payment p = new Payment();
        p.setPaymentId(paymentId);
        p.setRideId(rideId);
        p.setUserId(userId);
        p.setAmount(amount);
        p.setStatus(status);
        return p;
    }
}
