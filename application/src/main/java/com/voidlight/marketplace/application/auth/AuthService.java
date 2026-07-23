package com.voidlight.marketplace.application.auth;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import org.springframework.security.authentication.BadCredentialsException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.voidlight.marketplace.application.auth.dto.AuthResponse;
import com.voidlight.marketplace.application.auth.dto.LoginRequest;
import com.voidlight.marketplace.application.auth.dto.RefreshRequest;
import com.voidlight.marketplace.application.auth.dto.RegisterRequest;
import com.voidlight.marketplace.application.auth.ports.PasswordEncoder;
import com.voidlight.marketplace.application.auth.ports.TokenProvider;
import com.voidlight.marketplace.auth.domain.AuthRepository;
import com.voidlight.marketplace.auth.domain.AuthUser;
import com.voidlight.marketplace.auth.domain.Role;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthRepository authRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenProvider tokenProvider;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        authRepository.findByEmail(request.email()).ifPresent(u -> {
            throw new IllegalArgumentException("Email already registered");
        });
        AuthUser user = new AuthUser(
                UUID.randomUUID(),
                request.email(),
                passwordEncoder.encode(request.password()),
                Set.of(Role.CUSTOMER)
        );
        authRepository.save(user);
        String access = tokenProvider.generateAccessToken(user.email(), user.roles());
        String refresh = tokenProvider.generateRefreshToken(user.email(), user.roles());
        return new AuthResponse(access, refresh);
    }

    public AuthResponse login(LoginRequest request) {
        AuthUser user = authRepository.findByEmail(request.email())
                .orElseThrow(() -> new BadCredentialsException("Bad credentials"));
        if (!passwordEncoder.matches(request.password(), user.passwordHash())) {
            throw new BadCredentialsException("Bad credentials");
        }
        String access = tokenProvider.generateAccessToken(user.email(), user.roles());
        String refresh = tokenProvider.generateRefreshToken(user.email(), user.roles());
        return new AuthResponse(access, refresh);
    }

    public AuthResponse refresh(RefreshRequest request) {
        String email = tokenProvider.extractEmail(request.refreshToken());
        AuthUser user = authRepository.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("Bad credentials"));
        if (!tokenProvider.isTokenValid(request.refreshToken(), email) || !tokenProvider.isRefreshToken(request.refreshToken())) {
            throw new IllegalArgumentException("Invalid token");
        }
        String access = tokenProvider.generateAccessToken(user.email(), user.roles());
        String refresh = tokenProvider.generateRefreshToken(user.email(), user.roles());
        return new AuthResponse(access, refresh);
    }
}
