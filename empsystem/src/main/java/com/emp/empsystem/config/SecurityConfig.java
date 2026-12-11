
package com.emp.empsystem.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .authorizeHttpRequests(auth -> auth

                // Public pages and resources
                .requestMatchers(
                    "/",
                    "/home.css",
                    "/login",
                    "/style.css",
                    "/error",
                    "/favicon.ico"
                ).permitAll()

                // Regular employees can raise tickets
                .requestMatchers(
                    "/tickets/new",
                    "/tickets/save"
                ).hasRole("EMPLOYEE")

                // Admin access
                .requestMatchers(
                    "/dashboard",
                    "/admin/**",
                    "/tickets/**"
                ).hasRole("ADMIN")

                // Regular employee access
                .requestMatchers(
                    "/employee/**"
                ).hasRole("EMPLOYEE")

                // IT Support access
                .requestMatchers(
                    "/it-support/**"
                ).hasRole("IT_SUPPORT")

                // All other pages require login
                .anyRequest().authenticated()
            )

            // Login configuration
            .formLogin(login -> login
                .loginPage("/login")
                .defaultSuccessUrl("/default", true)
                .permitAll()
            )

            // Logout configuration
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            );

        return http.build();
    }
}
