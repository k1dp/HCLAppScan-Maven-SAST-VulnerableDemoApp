package com.example.vulnerableapp;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class VulnerableApplication {

    // VULNERABILITY: Using vulnerable Log4j 2.14.1 (CVE-2021-44228 - Log4Shell)
    private static final Logger logger = LogManager.getLogger(VulnerableApplication.class);

    public static void main(String[] args) {
        logger.info("Starting Vulnerable Demo Application...");
        SpringApplication.run(VulnerableApplication.class, args);
        logger.info("Application started on port 8080");
    }
}
