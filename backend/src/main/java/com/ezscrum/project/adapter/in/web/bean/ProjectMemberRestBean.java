package com.ezscrum.project.adapter.in.web.bean;

import java.util.List;

import com.ezscrum.account.domain.enums.RoleEnum;
import com.ezscrum.project.application.service.ProjectService.ProjectMemberDto;

public record ProjectMemberRestBean(
        long accountId,
        String username,
        String nickName,
        String displayName,
        String email,
        boolean enable,
        List<RoleEnum> roles
) {
    public static ProjectMemberRestBean from(ProjectMemberDto dto) {
        return new ProjectMemberRestBean(
                dto.accountId(), dto.username(), dto.nickName(), dto.displayName(),
                dto.email(), dto.enable(), dto.roles()
        );
    }
}