package com.ezscrum.pat.domain.model;

import com.ezscrum.pat.domain.enums.PatScope;

public class PersonalAccessToken {

    private long id;
    private long accountId;
    private String name;
    private String tokenPrefix;
    private String tokenHash;
    private PatScope scope;
    private Long expiresAt;
    private Long lastUsedAt;
    private boolean revoked;
    private long createTime;

    public long getId() {
        return id;
    }

    public PersonalAccessToken setId(long id) {
        this.id = id;
        return this;
    }

    public long getAccountId() {
        return accountId;
    }

    public PersonalAccessToken setAccountId(long accountId) {
        this.accountId = accountId;
        return this;
    }

    public String getName() {
        return name;
    }

    public PersonalAccessToken setName(String name) {
        this.name = name;
        return this;
    }

    public String getTokenPrefix() {
        return tokenPrefix;
    }

    public PersonalAccessToken setTokenPrefix(String tokenPrefix) {
        this.tokenPrefix = tokenPrefix;
        return this;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public PersonalAccessToken setTokenHash(String tokenHash) {
        this.tokenHash = tokenHash;
        return this;
    }

    public PatScope getScope() {
        return scope;
    }

    public PersonalAccessToken setScope(PatScope scope) {
        this.scope = scope;
        return this;
    }

    public Long getExpiresAt() {
        return expiresAt;
    }

    public PersonalAccessToken setExpiresAt(Long expiresAt) {
        this.expiresAt = expiresAt;
        return this;
    }

    public Long getLastUsedAt() {
        return lastUsedAt;
    }

    public PersonalAccessToken setLastUsedAt(Long lastUsedAt) {
        this.lastUsedAt = lastUsedAt;
        return this;
    }

    public boolean isRevoked() {
        return revoked;
    }

    public PersonalAccessToken setRevoked(boolean revoked) {
        this.revoked = revoked;
        return this;
    }

    public long getCreateTime() {
        return createTime;
    }

    public PersonalAccessToken setCreateTime(long createTime) {
        this.createTime = createTime;
        return this;
    }

    public boolean isActiveAt(long nowMillis) {
        if (revoked) {
            return false;
        }
        return expiresAt == null || expiresAt > nowMillis;
    }
}