package com.ezscrum.account.application.dto;

import java.util.List;

public record AccountDto(
        long id,
        String username,
        String nickName,
        String displayName,
        String email,
        boolean enable,
        boolean admin,
        long createTime,
        long updateTime,
        List<ProjectRoleDto> projectRoles
) {
}