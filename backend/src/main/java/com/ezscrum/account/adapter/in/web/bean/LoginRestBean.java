package com.ezscrum.account.adapter.in.web.bean;

public record LoginRestBean(
        String accessToken,
        String tokenType,
        long expiresIn,
        AuthUserRestBean user
) {
}