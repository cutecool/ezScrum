package com.ezscrum.account.adapter.out.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.account.domain.model.TokenObject;
import com.ezscrum.account.adapter.out.persistence.entity.TokenEntity;
import com.ezscrum.account.adapter.out.persistence.repository.TokenPoRepository;

@Repository
public class TokenGateway {

    private final TokenPoRepository tokenPoRepository;

    public TokenGateway(TokenPoRepository tokenPoRepository) {
        this.tokenPoRepository = tokenPoRepository;
    }

    @Transactional
    public long create(TokenObject token) {
        long currentTime = System.currentTimeMillis();
        TokenEntity entity = new TokenEntity();
        entity.setAccountObjectId(token.getAccountObjectId());
        entity.setPublicToken(token.getPublicToken());
        entity.setPrivateToken(token.getPrivateToken());
        entity.setPlatformType(token.getPlatformType());
        entity.setCreateTime(currentTime);
        entity.setUpdateTime(currentTime);
        return tokenPoRepository.saveAndFlush(entity).getObjectId();
    }

    @Transactional(readOnly = true)
    public List<TokenObject> getByAccountId(long accountObjectId) throws GatewayCheckException {
        return tokenPoRepository.findByAccountObjectIdOrderByObjectIdAsc(accountObjectId).stream()
                .map(this::toDomain)
                .toList();
    }

    @Transactional(readOnly = true)
    public TokenObject getByAccountWithPlatform(long accountObjectId, String platformType) throws GatewayCheckException {
        return tokenPoRepository.findByAccountObjectIdAndPlatformType(accountObjectId, platformType)
                .map(this::toDomain)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public TokenObject get(long tokenObjectId) throws GatewayCheckException {
        return tokenPoRepository.findById(tokenObjectId)
                .map(this::toDomain)
                .orElse(null);
    }

    @Transactional
    public boolean update(TokenObject token) {
        Optional<TokenEntity> opt = tokenPoRepository.findByAccountObjectIdAndPlatformType(
                token.getAccountObjectId(), token.getPlatformType());
        if (opt.isEmpty()) {
            return false;
        }
        TokenEntity entity = opt.get();
        entity.setPublicToken(token.getPublicToken());
        entity.setPrivateToken(token.getPrivateToken());
        entity.setUpdateTime(System.currentTimeMillis());
        tokenPoRepository.saveAndFlush(entity);
        return true;
    }

    @Transactional
    public boolean delete(long objectId) {
        if (!tokenPoRepository.existsById(objectId)) {
            return false;
        }
        tokenPoRepository.deleteById(objectId);
        tokenPoRepository.flush();
        return true;
    }

    private TokenObject toDomain(TokenEntity entity) {
        TokenObject token = new TokenObject();
        token.setObjectId(entity.getObjectId());
        token.setAccountObjectId(entity.getAccountObjectId());
        token.setPublicToken(entity.getPublicToken());
        token.setPrivateToken(entity.getPrivateToken());
        token.setPlatformType(entity.getPlatformType());
        token.setCreateTime(entity.getCreateTime());
        token.setUpdateTime(entity.getUpdateTime());
        return token;
    }
}
