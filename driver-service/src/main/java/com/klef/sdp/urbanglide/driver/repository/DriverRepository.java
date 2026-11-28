package com.klef.sdp.urbanglide.driver.repository;

import com.klef.sdp.urbanglide.driver.entity.Driver;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DriverRepository extends JpaRepository<Driver, Long> {

    List<Driver> findByAvailabilityTrue();

    List<Driver> findByAvailabilityTrueAndOnRideFalse();
}
