package com.ezscrum.security;

public record JwtClaims(
        long accountId,
        String username,
        boolean systemAdmin,
        long issuedAtEpochSeconds,
        long expiresAtEpochSeconds
) {
}
