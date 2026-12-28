package com.ezscrum.account.adapter.in.web.bean;

import com.ezscrum.account.application.service.AccountService.ProjectRoleDto;
import com.ezscrum.account.domain.enums.RoleEnum;

public record ProjectRoleRestBean(long id, long projectId, String projectName, RoleEnum role) {
    public static ProjectRoleRestBean from(ProjectRoleDto dto) {
        return new ProjectRoleRestBean(dto.id(), dto.projectId(), dto.projectName(), dto.role());
    }
}