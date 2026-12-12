
package com.example.indus.config;

import com.example.indus.Entity.User;
import com.example.indus.Repository.UserRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminAccountConfig {

    @Bean
    public CommandLineRunner createAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            if (!userRepository.existsByRole("ROLE_ADMIN")) {

                User admin = new User();

                admin.setName("Indus Admin");
                admin.setEmail("admin@indus.com");
                admin.setMobileNo("9999999999");

                admin.setPassword(
                        passwordEncoder.encode("Admin@123")
                );

                admin.setRole("ROLE_ADMIN");

                userRepository.save(admin);

                System.out.println("Admin account created successfully!");
            }
        };
    }
}
