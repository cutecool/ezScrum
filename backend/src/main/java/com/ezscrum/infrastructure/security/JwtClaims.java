package com.ezscrum.infrastructure.security;

public record JwtClaims(
        long accountId,
        String username,
        boolean systemAdmin,
        long issuedAtEpochSeconds,
        long expiresAtEpochSeconds
) {
}
