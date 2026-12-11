
package com.emp.empsystem.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.emp.empsystem.entity.User;
import com.emp.empsystem.repository.UserRepository;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initializeUsers(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            // Admin account
            if (!userRepository.existsByUsername("admin")) {

                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setRole("ADMIN");

                userRepository.save(admin);
            }

            // Regular Employee account
            if (!userRepository.existsByUsername("Rahul")) {

                User employee = new User();
                employee.setUsername("Rahul");
                employee.setPassword(passwordEncoder.encode("rahul123"));
                employee.setRole("EMPLOYEE");

                userRepository.save(employee);
            }

            // IT Support account
            if (!userRepository.existsByUsername("ITSupport")) {

                User support = new User();
                support.setUsername("ITSupport");
                support.setPassword(passwordEncoder.encode("support123"));
                support.setRole("IT_SUPPORT");

                userRepository.save(support);
            }
        };
    }
}
