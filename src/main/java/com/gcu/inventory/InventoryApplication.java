
package com.gcu.inventory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the Cloud Inventory Tracker application.
 * Initializes the Spring Boot application and its components.
 * Default user details auto-configuration is excluded because
 * the application uses a custom security configuration.
 */
@SpringBootApplication(exclude = org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration.class)
public class InventoryApplication {

    /**
     * Starts the Cloud Inventory Tracker application.
     *
     * @param args command-line arguments passed to the application
     */
    public static void main(String[] args) {
        SpringApplication.run(InventoryApplication.class, args);
    }
}
