package com.kartik.atm;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class KartikAtmApplication {
    public static void main(String[] args) {
        SpringApplication.run(KartikAtmApplication.class, args);
        System.out.println("===========================================");
        System.out.println("  KartikATM Banking System v1.0.0");
        System.out.println("  Starting on http://localhost:8080");
        System.out.println("===========================================");
    }
}
