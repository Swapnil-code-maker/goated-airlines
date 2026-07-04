package com.goatedairlines.v2;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Entry point for the Goated Airlines v2.0 REST API backend.
 *
 * <p>Version 2.0 is a ground-up Spring Boot re-platforming of the Version 1.0
 * console application. The proven booking, payment, and ticketing business
 * rules from v1.0 are preserved inside the service layer; everything above
 * the service layer (controllers, DTOs, security) is new.</p>
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class GoatedAirlinesV2Application {

    public static void main(String[] args) {
        SpringApplication.run(GoatedAirlinesV2Application.class, args);
    }

}
