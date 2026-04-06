package com.financedashboard.service;

import com.financedashboard.dto.AuthResponseDto;
import com.financedashboard.dto.LoginRequestDto;
import com.financedashboard.exception.BadRequestException;
import com.financedashboard.model.User;
import com.financedashboard.repository.UserRepository;
import com.financedashboard.security.JwtProperties;
import com.financedashboard.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserRepository userRepository;
    private final JwtProperties jwtProperties;

    @Transactional(readOnly = true)
    public AuthResponseDto login(LoginRequestDto request) {
        if (!jwtProperties.isEnabled()) {
            log.warn("JWT login attempted while JWT is disabled");
            throw new BadRequestException(
                    "JWT login is disabled. Use HTTP Basic authentication with your email and password.");
        }
        String email = request.getEmail().trim().toLowerCase();
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.getPassword()));
        User user =
                userRepository
                        .findByEmail(email)
                        .orElseThrow(() -> new IllegalStateException("User not found after authentication"));
        String token = jwtTokenProvider.createToken(user.getId(), user.getEmail(), user.getRole());
        log.info("Login successful userId={} role={}", user.getId(), user.getRole());
        return AuthResponseDto.builder()
                .token(token)
                .type("Bearer")
                .userId(user.getId())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }
}
