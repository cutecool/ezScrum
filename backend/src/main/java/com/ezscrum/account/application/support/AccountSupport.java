package com.ezscrum.account.application.support;

import java.util.Arrays;
import java.util.List;

import com.ezscrum.account.adapter.out.persistence.AccountDao;
import com.ezscrum.account.application.dto.AccountDto;
import com.ezscrum.account.application.dto.ProjectRoleDto;
import com.ezscrum.account.domain.enums.RoleEnum;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.account.domain.model.ProjectRole;
import com.ezscrum.account.domain.model.SystemRole;
import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.project.domain.model.ProjectObject;
import com.ezscrum.shared.domain.exception.ResourceNotFoundException;

public final class AccountSupport {

    private AccountSupport() {
    }

    public static AccountObject requireAccount(AccountDao accountDao, long accountId) {
        AccountObject account = accountDao.get(accountId);
        if (account == null) {
            throw new ResourceNotFoundException("Account not found: " + accountId);
        }
        return account;
    }

    public static AccountDto toDto(AccountDao accountDao, ProjectDao projectDao, AccountObject account) {
        SystemRole sysRole = accountDao.getSystemRole(account.getId());
        boolean isAdmin = sysRole != null && sysRole.getRole() != null
                && Arrays.stream(sysRole.getRole().split(","))
                        .anyMatch(token -> "admin".equalsIgnoreCase(token.trim()));
        List<ProjectRoleDto> roles = accountDao.getProjectRoles(account.getId()).stream()
                .filter(r -> r.getRole() != null && r.getRole() != RoleEnum.DISABLE)
                .map(r -> toRoleDto(projectDao, r))
                .toList();
        return new AccountDto(
                account.getId(),
                account.getUsername(),
                account.getNickName(),
                account.getDisplayName(),
                account.getEmail(),
                account.getEnable(),
                isAdmin,
                account.getCreateTime(),
                account.getUpdateTime(),
                roles
        );
    }

    private static ProjectRoleDto toRoleDto(ProjectDao projectDao, ProjectRole role) {
        ProjectObject project = projectDao.get(role.getProjectId());
        String projectName = project != null ? project.getName() : "";
        return new ProjectRoleDto(role.getId(), role.getProjectId(), projectName, role.getRole());
    }
}