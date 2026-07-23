package com.voidlight.marketplace.auth.domain;

import java.util.Set;
import java.util.UUID;

/**
 * Authentication domain aggregate root.
 * Represents a user within the Auth Bounded Context.
 */
public record AuthUser(
    UUID id,
    String email,
    String passwordHash,
    Set<Role> roles
) {
}
