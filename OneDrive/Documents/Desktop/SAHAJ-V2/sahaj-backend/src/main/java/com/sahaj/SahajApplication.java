package com.sahaj;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SahajApplication {

    public static void main(String[] args) {
        SpringApplication.run(SahajApplication.class, args);
    }
}
