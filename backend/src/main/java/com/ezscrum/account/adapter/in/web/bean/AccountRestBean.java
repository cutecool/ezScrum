package com.ezscrum.account.adapter.in.web.bean;

import java.util.List;

import com.ezscrum.account.application.service.AccountService.AccountDto;

public record AccountRestBean(
        long id,
        String username,
        String nickName,
        String displayName,
        String email,
        boolean enable,
        boolean admin,
        long createTime,
        long updateTime,
        List<ProjectRoleRestBean> projectRoles
) {
    public static AccountRestBean from(AccountDto dto) {
        return new AccountRestBean(
                dto.id(), dto.username(), dto.nickName(), dto.displayName(),
                dto.email(), dto.enable(), dto.admin(), dto.createTime(), dto.updateTime(),
                dto.projectRoles().stream().map(ProjectRoleRestBean::from).toList()
        );
    }
}