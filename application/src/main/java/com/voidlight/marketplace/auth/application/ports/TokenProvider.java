package com.voidlight.marketplace.application.auth.ports;

/**
 * Token port for generating and validating JWT tokens.
 * This is a domain port (outbound from application layer to infrastructure).
 */
public interface TokenProvider {
    String generateAccessToken(String email, Object roles);
    String generateRefreshToken(String email, Object roles);
    String extractEmail(String token);
    boolean isTokenValid(String token, String email);
    boolean isRefreshToken(String token);
}
