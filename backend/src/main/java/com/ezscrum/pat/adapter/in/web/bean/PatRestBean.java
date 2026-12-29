package com.ezscrum.pat.adapter.in.web.bean;

import com.ezscrum.pat.application.dto.PatDto;
import com.fasterxml.jackson.annotation.JsonProperty;

public record PatRestBean(
        @JsonProperty("Id") long id,
        @JsonProperty("AccountId") long accountId,
        @JsonProperty("Name") String name,
        @JsonProperty("TokenPrefix") String tokenPrefix,
        @JsonProperty("Scope") String scope,
        @JsonProperty("ExpiresAt") Long expiresAt,
        @JsonProperty("LastUsedAt") Long lastUsedAt,
        @JsonProperty("Revoked") boolean revoked,
        @JsonProperty("CreateTime") long createTime
) {
    public static PatRestBean from(PatDto dto) {
        return new PatRestBean(
                dto.id(),
                dto.accountId(),
                dto.name(),
                dto.tokenPrefix(),
                dto.scope().getValue(),
                dto.expiresAt(),
                dto.lastUsedAt(),
                dto.revoked(),
                dto.createTime()
        );
    }
}