package com.ezscrum.project.adapter.in.web.bean;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

import com.ezscrum.account.domain.enums.RoleEnum;
import com.ezscrum.project.application.service.ProjectService.ProjectMemberDto;

public record ProjectMemberRestBean(
        @JsonProperty("AccountId") long accountId,
        @JsonProperty("Username") String username,
        @JsonProperty("NickName") String nickName,
        @JsonProperty("DisplayName") String displayName,
        @JsonProperty("Email") String email,
        @JsonProperty("Enable") boolean enable,
        @JsonProperty("Roles") List<RoleEnum> roles
) {
    public static ProjectMemberRestBean from(ProjectMemberDto dto) {
        return new ProjectMemberRestBean(
                dto.accountId(), dto.username(), dto.nickName(), dto.displayName(),
                dto.email(), dto.enable(), dto.roles()
        );
    }
}