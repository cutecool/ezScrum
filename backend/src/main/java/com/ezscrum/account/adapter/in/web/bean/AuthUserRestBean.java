package com.ezscrum.account.adapter.in.web.bean;

import java.util.LinkedHashMap;
import java.util.Map;

import com.ezscrum.infrastructure.security.EzScrumUserPrincipal;
import com.fasterxml.jackson.annotation.JsonProperty;

public record AuthUserRestBean(
        @JsonProperty("Id") long id,
        @JsonProperty("Username") String username,
        @JsonProperty("NickName") String nickName,
        @JsonProperty("Email") String email,
        @JsonProperty("Admin") boolean admin,
        @JsonProperty("ProjectPermissions") Map<Long, ProjectPermissionRestBean> projectPermissions
) {
    public static AuthUserRestBean from(EzScrumUserPrincipal principal) {
        Map<Long, ProjectPermissionRestBean> perms = new LinkedHashMap<>();
        principal.getProjectPermissions().forEach((k, v) -> perms.put(k, ProjectPermissionRestBean.from(v)));
        return new AuthUserRestBean(
                principal.getAccountId(),
                principal.getUsername(),
                principal.getNickName(),
                principal.getEmail(),
                principal.isSystemAdmin(),
                perms
        );
    }
}