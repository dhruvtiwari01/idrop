
package com.idrop.service;

import com.idrop.dto.*;
import com.idrop.entity.*;
import com.idrop.exception.AppException;
import com.idrop.repository.*;
import com.idrop.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final DeliveryAgentRepository agentRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new AppException("Email already registered", HttpStatus.CONFLICT);
        }
        Role role = Role.normalize(request.role());
        AppUser user = userRepository.save(AppUser.builder()
                .name(request.name())
                .email(request.email())
                .phone(request.phone())
                .password(passwordEncoder.encode(request.password()))
                .role(role)
                .build());
        if (role == Role.RIDER || role == Role.AGENT) {
            agentRepository.save(DeliveryAgent.builder()
                    .user(user)
                    .available(true)
                    .activeOrders(0)
                    .completedOrders(0)
                    .rating(4.8)
                    .currentLat(12.9716)
                    .currentLng(77.5946)
                    .build());
        }
        return response(user);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        AppUser user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));
        return response(user);
    }

    public AuthResponse refresh(String refreshToken) {
        String email = jwtService.username(refreshToken);
        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));
        return response(user);
    }

    private AuthResponse response(AppUser user) {
        var details = User.withUsername(user.getEmail()).password(user.getPassword()).roles(user.getRole().name()).build();
        return new AuthResponse(jwtService.generate(details), jwtService.generateRefresh(details),
                user.getName(), user.getEmail(), user.getRole().name());
    }
}
