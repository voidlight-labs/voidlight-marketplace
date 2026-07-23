package com.voidlight.marketplace.infrastructure.security.adapter;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.voidlight.marketplace.application.auth.ports.TokenProvider;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;

@Component
public class JwtTokenAdapter implements TokenProvider {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.access-token-exp-minutes:60}")
    private long accessExp;

    @Value("${jwt.refresh-token-exp-minutes:43200}")
    private long refreshExp;

    private SecretKey getKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public String generateAccessToken(String email, Object roles) {
        return buildToken(email, roles, accessExp, "access");
    }

    @Override
    public String generateRefreshToken(String email, Object roles) {
        return buildToken(email, roles, refreshExp, "refresh");
    }

    private String buildToken(String email, Object roles, long minutes, String type) {
        Instant now = Instant.now();
        @SuppressWarnings("unchecked")
        List<String> roleList = ((Iterable<?>) roles).iterator().hasNext() 
            ? ((Iterable<Object>) roles).stream().map(Object::toString).collect(Collectors.toList())
            : List.of();
        return Jwts.builder()
                .setSubject(email)
                .claim("roles", roleList)
                .claim("type", type)
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(now.plus(minutes, ChronoUnit.MINUTES)))
                .signWith(getKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    @Override
    public String extractEmail(String token) {
        return parseClaims(token).getSubject();
    }

    @Override
    public boolean isTokenValid(String token, String email) {
        Claims claims = parseClaims(token);
        String tokenEmail = claims.getSubject();
        Date expiration = claims.getExpiration();
        return tokenEmail.equals(email) && expiration.after(new Date());
    }

    @Override
    public boolean isRefreshToken(String token) {
        return "refresh".equals(parseClaims(token).get("type", String.class));
    }

    private Claims parseClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
