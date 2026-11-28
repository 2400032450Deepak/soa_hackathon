package com.klef.sdp.urbanglide.driver.client;

import com.klef.sdp.urbanglide.driver.dto.RideResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "ride-service", fallback = RideClientFallback.class)
public interface RideClient {

    @GetMapping("/api/rides/driver/{driverId}")
    List<RideResponse> getRidesByDriver(@PathVariable("driverId") Long driverId);
}
