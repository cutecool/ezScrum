package com.ezscrum.account.domain.model;

import java.security.SecureRandom;

public class TokenObject {

    private static final int TOKEN_LENGTH = 60;
    private static final String TOKEN_CHARS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final SecureRandom RANDOM = new SecureRandom();

    private long objectId = -1;
    private String publicToken = "";
    private String privateToken = "";
    private String platformType = "";
    private long accountObjectId = -1;
    private long createTime = -1;
    private long updateTime = -1;

    public void rehash() {
        this.publicToken = randomToken(TOKEN_LENGTH);
        this.privateToken = randomToken(TOKEN_LENGTH);
    }

    private static String randomToken(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(TOKEN_CHARS.charAt(RANDOM.nextInt(TOKEN_CHARS.length())));
        }
        return sb.toString();
    }

    public void setObjectId(long objectId) {
        this.objectId = objectId;
    }

    public void setPublicToken(String publicToken) {
        this.publicToken = publicToken;
    }

    public void setPrivateToken(String privateToken) {
        this.privateToken = privateToken;
    }

    public void setPlatformType(String platformType) {
        this.platformType = platformType;
    }

    public void setAccountObjectId(long accountObjectId) {
        this.accountObjectId = accountObjectId;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(long updateTime) {
        this.updateTime = updateTime;
    }

    public long getObjectId() {
        return objectId;
    }

    public long getAccountObjectId() {
        return accountObjectId;
    }

    public String getPublicToken() {
        return publicToken;
    }

    public String getPrivateToken() {
        return privateToken;
    }

    public String getPlatformType() {
        return platformType;
    }

    public long getCreateTime() {
        return createTime;
    }

    public long getUpdateTime() {
        return updateTime;
    }
}
