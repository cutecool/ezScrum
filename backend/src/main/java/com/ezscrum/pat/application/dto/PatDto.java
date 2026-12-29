package com.ezscrum.pat.application.dto;

import com.ezscrum.pat.domain.enums.PatScope;
import com.ezscrum.pat.domain.model.PersonalAccessToken;

public record PatDto(
        long id,
        long accountId,
        String name,
        String tokenPrefix,
        PatScope scope,
        Long expiresAt,
        Long lastUsedAt,
        boolean revoked,
        long createTime
) {
    public static PatDto from(PersonalAccessToken token) {
        return new PatDto(
                token.getId(),
                token.getAccountId(),
                token.getName(),
                token.getTokenPrefix(),
                token.getScope(),
                token.getExpiresAt(),
                token.getLastUsedAt(),
                token.isRevoked(),
                token.getCreateTime()
        );
    }
}