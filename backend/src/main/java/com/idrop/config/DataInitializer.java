package com.idrop.config;

import com.idrop.entity.*;
import com.idrop.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {
    private final UserRepository userRepository;
    private final DeliveryAgentRepository agentRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner seedUsers() {
        return args -> {
            if (!userRepository.existsByEmail("admin@idrop.local")) {
                userRepository.save(AppUser.builder()
                        .name("Admin").email("admin@idrop.local").phone("9999999999")
                        .password(passwordEncoder.encode("password")).role(Role.ADMIN).build());
            }
            if (!userRepository.existsByEmail("agent@idrop.local")) {
                AppUser agentUser = userRepository.save(AppUser.builder()
                        .name("Agent One").email("agent@idrop.local").phone("8888888888")
                        .password(passwordEncoder.encode("password")).role(Role.RIDER).build());
                agentRepository.save(DeliveryAgent.builder().user(agentUser).available(true)
                        .activeOrders(0).completedOrders(12).rating(4.8)
                        .currentLat(12.9716).currentLng(77.5946).build());
            }
        };
    }
}
