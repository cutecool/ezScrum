package com.ezscrum.project.application.dto;

import java.util.List;

import com.ezscrum.account.domain.enums.RoleEnum;

public record ProjectMemberDto(
        long accountId,
        String username,
        String nickName,
        String displayName,
        String email,
        boolean enable,
        List<RoleEnum> roles
) {
}