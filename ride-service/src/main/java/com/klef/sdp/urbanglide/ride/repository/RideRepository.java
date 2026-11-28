package com.klef.sdp.urbanglide.ride.repository;

import com.klef.sdp.urbanglide.ride.entity.Ride;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RideRepository extends JpaRepository<Ride, Long> {

    List<Ride> findByUserId(String userId);

    List<Ride> findByDriverId(String driverId);
}
