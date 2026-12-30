package com.shms.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Unified Modular Monolith entry point composing all 14 SHMS domain modules into one Spring Boot JVM.
 */
@EnableScheduling
@SpringBootApplication
@ComponentScan(basePackages = "com.shms")
@EntityScan(basePackages = "com.shms")
@EnableJpaRepositories(basePackages = "com.shms")
public class ShmsModularApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShmsModularApplication.class, args);
    }
}
