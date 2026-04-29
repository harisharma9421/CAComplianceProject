package com.smartca;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class SmartCaApplicationTests {

    @Test
    void contextLoads() {
        // verifies Spring context starts up successfully
    }
}
