package com.kartik.atm;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class KartikAtmApplicationTests {
    @Test
    void contextLoads() {
        System.out.println("KartikATM Application context loaded successfully!");
    }
}
