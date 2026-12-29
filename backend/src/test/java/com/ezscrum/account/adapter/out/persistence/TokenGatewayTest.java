package com.ezscrum.account.adapter.out.persistence;

import com.ezscrum.shared.adapter.out.persistence.BaseGatewayTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.account.domain.model.TokenObject;

class TokenGatewayTest extends BaseGatewayTest {

    @Autowired
    private TokenGateway tokenGateway;

    @BeforeEach
    void setUp() {
        clearAllData();
    }

    @Test
    void Should_CreateSuccess_When_CreateToken() {
        final long accountObjectId = 123;
        final String platformType = "android";

        TokenObject token = new TokenObject();
        token.setAccountObjectId(accountObjectId);
        token.setPlatformType(platformType);
        token.rehash();

        long id = tokenGateway.create(token);

        TokenObject tokenFromDB = getTokenById(id);
        assertEquals(1, tokenFromDB.getObjectId());
        assertEquals(accountObjectId, tokenFromDB.getAccountObjectId());
        assertEquals(platformType, tokenFromDB.getPlatformType());
        assertFalse(tokenFromDB.getPublicToken().isEmpty());
        assertFalse(tokenFromDB.getPrivateToken().isEmpty());
        assertTrue(tokenFromDB.getCreateTime() > 0);
        assertTrue(tokenFromDB.getUpdateTime() > 0);
    }

    @Test
    void Should_GetOneToken_When_GetTokenById() throws GatewayCheckException {
        final long id = 2;
        createTokenData();

        TokenObject token = tokenGateway.get(id);

        assertEquals(id, token.getObjectId());
        assertEquals(22, token.getAccountObjectId());
        assertEquals("PUBLIC_KEY", token.getPublicToken());
        assertEquals("PRIVATE_KEY", token.getPrivateToken());
        assertEquals("PLATFORM", token.getPlatformType());
        assertTrue(token.getCreateTime() > 0);
        assertTrue(token.getUpdateTime() > 0);
    }

    @Test
    void Should_GetOneToken_When_GetTokenByAccountWithPlatform() throws GatewayCheckException {
        final long accountObjectId = 22;
        final String platform = "PLATFORM2";
        createTokenData();

        TokenObject token = tokenGateway.getByAccountWithPlatform(accountObjectId, platform);

        assertEquals(4, token.getObjectId());
        assertEquals(accountObjectId, token.getAccountObjectId());
        assertEquals(platform, token.getPlatformType());
    }

    @Test
    void Should_GetOneToken_When_GetTokenByAccountObjectId() throws GatewayCheckException {
        final long accountObjectId = 22;
        createTokenData();

        List<TokenObject> tokens = tokenGateway.getByAccountId(accountObjectId);

        assertEquals(2, tokens.size());
        assertEquals(2, tokens.get(0).getObjectId());
        assertEquals(accountObjectId, tokens.get(0).getAccountObjectId());
        assertEquals(4, tokens.get(1).getObjectId());
        assertEquals(accountObjectId, tokens.get(1).getAccountObjectId());
    }

    @Test
    void Should_UpdateSuccess_When_UpdateFirstToken() throws InterruptedException, GatewayCheckException {
        final long id = 1;
        createTokenData();

        TokenObject token = tokenGateway.get(id);
        Thread.sleep(100);
        token.setPublicToken("new_public_token");
        token.setPrivateToken("new_private_token");
        token.rehash();
        boolean success = tokenGateway.update(token);
        assertTrue(success);

        TokenObject tokenFromDB = tokenGateway.get(id);
        assertEquals(token.getAccountObjectId(), tokenFromDB.getAccountObjectId());
        assertNotEquals("PUBLIC_KEY", tokenFromDB.getPublicToken());
        assertNotEquals("PRIVATE_KEY", tokenFromDB.getPrivateToken());
        assertEquals(token.getPlatformType(), tokenFromDB.getPlatformType());
        assertEquals(60, tokenFromDB.getPublicToken().length());
        assertEquals(60, tokenFromDB.getPrivateToken().length());
        assertEquals(token.getCreateTime(), tokenFromDB.getCreateTime());
        assertTrue(tokenFromDB.getUpdateTime() > token.getUpdateTime());
    }

    @Test
    void Should_DeleteSuccess_When_DeleteOneToken() throws GatewayCheckException {
        createTokenData();

        boolean result = tokenGateway.delete(1);

        assertTrue(result);
        TokenObject token = tokenGateway.get(1);
        assertNull(token);
    }
}
