package com.voidlight.marketplace.auth.domain;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository port for AuthUser within the Auth Bounded Context.
 * This is a domain port (inbound to application layer).
 */
public interface AuthRepository {
    Optional<AuthUser> findByEmail(String email);
    AuthUser save(AuthUser user);
    Optional<AuthUser> findById(UUID id);
}
