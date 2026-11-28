package com.klef.sdp.urbanglide.eureka;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Plain JUnit 5 unit tests for EurekaServerApplication.
 * No Spring context required.
 */
class EurekaServerApplicationTests {

    @Test
    void mainClassExists() {
        assertDoesNotThrow(() -> EurekaServerApplication.class.getName());
    }

    @Test
    void mainClassIsAnnotatedCorrectly() {
        // Verify the class has @SpringBootApplication (meta-annotation present)
        boolean hasSpringBootApp = java.util.Arrays.stream(
                        EurekaServerApplication.class.getAnnotations())
                .anyMatch(a -> a.annotationType().getSimpleName()
                        .equals("SpringBootApplication"));
        assertTrue(hasSpringBootApp, "EurekaServerApplication must be annotated with @SpringBootApplication");
    }

    @Test
    void mainMethodIsCallable() {
        // Verify the class exposes a public static main method
        assertDoesNotThrow(() -> {
            java.lang.reflect.Method main = EurekaServerApplication.class
                    .getMethod("main", String[].class);
            assertNotNull(main);
        });
    }
}
