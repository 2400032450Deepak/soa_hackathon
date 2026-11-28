package com.klef.sdp.urbanglide.driver.client;

import com.klef.sdp.urbanglide.driver.dto.RideResponse;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class RideClientFallback implements RideClient {

    @Override
    public List<RideResponse> getRidesByDriver(Long driverId) {
        return Collections.emptyList();
    }
}
