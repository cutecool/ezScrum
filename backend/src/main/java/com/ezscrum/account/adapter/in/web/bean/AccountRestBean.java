package com.ezscrum.account.adapter.in.web.bean;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

import com.ezscrum.account.application.service.AccountService.AccountDto;

public record AccountRestBean(
        @JsonProperty("Id") long id,
        @JsonProperty("Username") String username,
        @JsonProperty("NickName") String nickName,
        @JsonProperty("DisplayName") String displayName,
        @JsonProperty("Email") String email,
        @JsonProperty("Enable") boolean enable,
        @JsonProperty("Admin") boolean admin,
        @JsonProperty("CreateTime") long createTime,
        @JsonProperty("UpdateTime") long updateTime,
        @JsonProperty("ProjectRoles") List<ProjectRoleRestBean> projectRoles
) {
    public static AccountRestBean from(AccountDto dto) {
        return new AccountRestBean(
                dto.id(), dto.username(), dto.nickName(), dto.displayName(),
                dto.email(), dto.enable(), dto.admin(), dto.createTime(), dto.updateTime(),
                dto.projectRoles().stream().map(ProjectRoleRestBean::from).toList()
        );
    }
}