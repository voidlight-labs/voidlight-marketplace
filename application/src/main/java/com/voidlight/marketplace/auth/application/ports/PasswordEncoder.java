package com.voidlight.marketplace.application.auth.ports;

/**
 * Password encoder port.
 * This is a domain port (outbound from application layer to infrastructure).
 */
public interface PasswordEncoder {
    String encode(String rawPassword);
    boolean matches(String rawPassword, String encodedPassword);
}
