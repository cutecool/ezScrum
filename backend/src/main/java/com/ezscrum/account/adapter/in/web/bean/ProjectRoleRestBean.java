package com.ezscrum.account.adapter.in.web.bean;

import com.fasterxml.jackson.annotation.JsonProperty;

import com.ezscrum.account.application.service.AccountService.ProjectRoleDto;
import com.ezscrum.account.domain.enums.RoleEnum;

public record ProjectRoleRestBean(
        @JsonProperty("Id") long id,
        @JsonProperty("ProjectId") long projectId,
        @JsonProperty("ProjectName") String projectName,
        @JsonProperty("Role") RoleEnum role
) {
    public static ProjectRoleRestBean from(ProjectRoleDto dto) {
        return new ProjectRoleRestBean(dto.id(), dto.projectId(), dto.projectName(), dto.role());
    }
}