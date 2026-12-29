package com.ezscrum.pat.adapter.out.persistence;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.ezscrum.pat.adapter.out.persistence.entity.PersonalAccessTokenPo;
import com.ezscrum.pat.adapter.out.persistence.repository.PersonalAccessTokenPoRepository;
import com.ezscrum.pat.domain.enums.PatScope;
import com.ezscrum.pat.domain.model.PersonalAccessToken;

@Repository
public class PersonalAccessTokenGateway {

    public static final String TOKEN_PREFIX = "ezs_pat_";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final PersonalAccessTokenPoRepository repository;

    public PersonalAccessTokenGateway(PersonalAccessTokenPoRepository repository) {
        this.repository = repository;
    }

    public String generateRawToken() {
        byte[] randomBytes = new byte[32];
        SECURE_RANDOM.nextBytes(randomBytes);
        return TOKEN_PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }

    public static String sha256Hex(String rawToken) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }

    public PersonalAccessToken create(PersonalAccessToken token) {
        PersonalAccessTokenPo po = new PersonalAccessTokenPo();
        po.setAccountId(token.getAccountId());
        po.setName(token.getName());
        po.setTokenPrefix(token.getTokenPrefix());
        po.setTokenHash(token.getTokenHash());
        po.setScope(token.getScope().name());
        po.setExpiresAt(token.getExpiresAt());
        po.setLastUsedAt(token.getLastUsedAt());
        po.setRevoked(token.isRevoked());
        po.setCreateTime(token.getCreateTime() > 0 ? token.getCreateTime() : System.currentTimeMillis());
        return toDomain(repository.save(po));
    }

    public Optional<PersonalAccessToken> findById(long id) {
        return repository.findById(id).map(this::toDomain);
    }

    public Optional<PersonalAccessToken> findByRawToken(String rawToken) {
        if (rawToken == null || !rawToken.startsWith(TOKEN_PREFIX)) {
            return Optional.empty();
        }
        return repository.findByTokenHash(sha256Hex(rawToken)).map(this::toDomain);
    }

    public List<PersonalAccessToken> findByAccountId(long accountId) {
        return repository.findByAccountIdOrderByCreateTimeDesc(accountId).stream()
                .map(this::toDomain)
                .toList();
    }

    public void touchLastUsed(long id, long nowMillis) {
        repository.findById(id).ifPresent(po -> {
            po.setLastUsedAt(nowMillis);
            repository.save(po);
        });
    }

    public void revoke(long id) {
        repository.findById(id).ifPresent(po -> {
            po.setRevoked(true);
            repository.save(po);
        });
    }

    private PersonalAccessToken toDomain(PersonalAccessTokenPo po) {
        return new PersonalAccessToken()
                .setId(po.getId())
                .setAccountId(po.getAccountId())
                .setName(po.getName())
                .setTokenPrefix(po.getTokenPrefix())
                .setTokenHash(po.getTokenHash())
                .setScope(PatScope.valueOf(po.getScope()))
                .setExpiresAt(po.getExpiresAt())
                .setLastUsedAt(po.getLastUsedAt())
                .setRevoked(po.isRevoked())
                .setCreateTime(po.getCreateTime());
    }
}