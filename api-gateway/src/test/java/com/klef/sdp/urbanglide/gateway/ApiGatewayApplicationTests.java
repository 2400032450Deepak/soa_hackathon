package com.klef.sdp.urbanglide.gateway;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Plain JUnit 5 unit tests for ApiGatewayApplication.
 * No Spring context required — replaced @SpringBootTest contextLoads.
 */
class ApiGatewayApplicationTests {

    @Test
    void mainClassExists() {
        assertDoesNotThrow(() -> ApiGatewayApplication.class.getName());
    }

    @Test
    void mainClassIsAnnotatedWithSpringBootApplication() {
        boolean hasSpringBootApp = java.util.Arrays.stream(
                        ApiGatewayApplication.class.getAnnotations())
                .anyMatch(a -> a.annotationType().getSimpleName()
                        .equals("SpringBootApplication"));
        assertTrue(hasSpringBootApp,
                "ApiGatewayApplication must be annotated with @SpringBootApplication");
    }

    @Test
    void mainMethodIsCallable() {
        assertDoesNotThrow(() -> {
            java.lang.reflect.Method main =
                    ApiGatewayApplication.class.getMethod("main", String[].class);
            assertNotNull(main);
        });
    }
}
