package com.ezscrum.account.adapter.in.web.bean;

import java.util.Map;

import com.ezscrum.infrastructure.security.EzScrumUserPrincipal;
import com.ezscrum.infrastructure.security.ProjectPermission;

public record AuthUserRestBean(
        long id,
        String username,
        String nickName,
        String email,
        boolean admin,
        Map<Long, ProjectPermission> projectPermissions
) {
    public static AuthUserRestBean from(EzScrumUserPrincipal principal) {
        return new AuthUserRestBean(
                principal.getAccountId(),
                principal.getUsername(),
                principal.getNickName(),
                principal.getEmail(),
                principal.isSystemAdmin(),
                principal.getProjectPermissions()
        );
    }
}