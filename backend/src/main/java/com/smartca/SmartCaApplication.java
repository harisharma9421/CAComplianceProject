package com.smartca;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableJpaAuditing
@EnableAsync
@EnableScheduling
public class SmartCaApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartCaApplication.class, args);
        System.out.println("Backend is successfully running on port number: 8080");
    }
}
