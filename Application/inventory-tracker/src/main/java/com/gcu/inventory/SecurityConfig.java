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

@Configuration
public class SecurityConfig {
    // Configure a unique APP_USERNAME and a strong APP_PASSWORD before cloud use.
    // Local automated tests may omit both and use the isolated test profile.
    @Bean
    UserDetailsService users(@Value("${APP_USERNAME:}") String username,
                             @Value("${APP_PASSWORD:}") String password,
                             PasswordEncoder encoder, Environment environment) {
        if (username.isBlank() && password.isBlank()) {
            if (environment.acceptsProfiles(org.springframework.core.env.Profiles.of("test"))) {
                return new InMemoryUserDetailsManager(
                        User.withUsername("test-user").password(encoder.encode("test-password"))
                                .roles("USER").build());
            }
            throw new IllegalStateException("Set APP_USERNAME and APP_PASSWORD before starting the application.");
        }
        if (username.isBlank() || password.isBlank()) {
            throw new IllegalStateException("Set both APP_USERNAME and APP_PASSWORD, or leave both unset for local tests.");
        }
        return new InMemoryUserDetailsManager(
                User.withUsername(username).password(encoder.encode(password)).roles("USER").build());
    }

    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    SecurityFilterChain security(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(a -> a.anyRequest().authenticated())
                .formLogin(f -> f.defaultSuccessUrl("/items", true))
                .httpBasic(b -> b.disable()).build();
    }
}
