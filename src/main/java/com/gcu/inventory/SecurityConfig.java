
package com.gcu.inventory;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.core.env.Environment;

/**
 * Configures authentication and security for the Cloud
 * Inventory Tracker application.
 * Protects application routes and manages user credentials
 * using Spring Security and BCrypt password hashing.
 */
@Configuration
public class SecurityConfig {

    /**
     * Configures user authentication using environment variables.
     * Allows isolated test credentials when the test profile is active.
     *
     * @param username the configured application username
     * @param password the configured application password
     * @param encoder the password encoder
     * @param environment the active application environment
     * @return the configured user details service
     * @throws IllegalStateException if required credentials are missing
     */
    @Bean
    UserDetailsService users(@Value("${APP_USERNAME:}") String username,
                             @Value("${APP_PASSWORD:}") String password,
                             PasswordEncoder encoder, Environment environment) {

        // Configure unique credentials before cloud deployment.
        // Local automated tests may use the isolated test profile.
        if (username.isBlank() && password.isBlank()) {
            if (environment.acceptsProfiles(
                    org.springframework.core.env.Profiles.of("test"))) {
                return new InMemoryUserDetailsManager(
                        User.withUsername("test-user")
                                .password(encoder.encode("test-password"))
                                .roles("USER").build());
            }

            throw new IllegalStateException(
                    "Set APP_USERNAME and APP_PASSWORD before starting the application.");
        }

        if (username.isBlank() || password.isBlank()) {
            throw new IllegalStateException(
                    "Set both APP_USERNAME and APP_PASSWORD, or leave both unset for local tests.");
        }

        return new InMemoryUserDetailsManager(
                User.withUsername(username)
                        .password(encoder.encode(password))
                        .roles("USER").build());
    }

    /**
     * Creates a BCrypt password encoder for secure password hashing.
     *
     * @return the configured password encoder
     */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Configures application access and form-based authentication.
     * Requires authentication for application requests and redirects
     * authenticated users to the inventory list.
     *
     * @param http the HTTP security configuration
     * @return the configured security filter chain
     * @throws Exception if security configuration fails
     */
    @Bean
    SecurityFilterChain security(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(a -> a.anyRequest().authenticated())
                .formLogin(f -> f.defaultSuccessUrl("/items", true))
                .httpBasic(b -> b.disable()).build();
    }
}
