package com.buddy.devops;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GreetingServiceTest {
    private final GreetingService service = new GreetingService();

    @Test void defaultsForNoName() {
        assertEquals("Hello, DevOps Engineer!", service.message(null));
        assertEquals("Hello, DevOps Engineer!", service.message("  "));
    }

    @Test void greetsByName() {
        assertEquals("Hello, Buddy! Your Java app is running on Tomcat.", service.message(" Buddy "));
    }

    @Test void capsLongName() {
        assertTrue(service.message("x".repeat(100)).contains("x".repeat(50) + "!"));
    }
}
