package com.ezscrum.account.adapter.in.web.bean;

import com.fasterxml.jackson.annotation.JsonProperty;

public record LoginRestBean(
        @JsonProperty("AccessToken") String accessToken,
        @JsonProperty("TokenType") String tokenType,
        @JsonProperty("ExpiresIn") long expiresIn,
        @JsonProperty("User") AuthUserRestBean user
) {
}