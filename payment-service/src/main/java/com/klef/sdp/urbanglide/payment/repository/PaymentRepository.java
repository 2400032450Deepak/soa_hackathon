package com.klef.sdp.urbanglide.payment.repository;

import com.klef.sdp.urbanglide.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByRideId(Long rideId);

    List<Payment> findByUserId(Long userId);
}
