package com.klef.sdp.urbanglide.gateway.configuration;

import org.springframework.context.annotation.Configuration;

/**
 * Development configuration: gateway-level JWT interception is disabled so
 * proxied service endpoints can be tested without a Bearer token.
 */
@Configuration
public class GatewayWebConfig {
    // Intentionally no JWT interceptor registration.
}
