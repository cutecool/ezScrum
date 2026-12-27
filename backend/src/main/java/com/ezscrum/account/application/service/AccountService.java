package com.ezscrum.account.application.service;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountDao;
import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.account.domain.enums.RoleEnum;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.project.domain.model.ProjectObject;
import com.ezscrum.account.domain.model.ProjectRole;
import com.ezscrum.account.domain.model.SystemRole;
import com.ezscrum.shared.domain.exception.ConflictException;
import com.ezscrum.shared.domain.exception.ResourceNotFoundException;

@Service
public class AccountService {

    private final AccountDao accountDao;
    private final ProjectDao projectDao;

    public AccountService(AccountDao accountDao, ProjectDao projectDao) {
        this.accountDao = accountDao;
        this.projectDao = projectDao;
    }

    public record ProjectRoleDto(long id, long projectId, String projectName, RoleEnum role) {
    }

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

    @Transactional(readOnly = true)
    public List<AccountDto> listAccounts() {
        return accountDao.getAllAccounts().stream()
                .sorted(Comparator.comparing(AccountObject::getDisplayName, String.CASE_INSENSITIVE_ORDER))
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public AccountDto getAccount(long accountId) {
        AccountObject account = requireAccount(accountId);
        return toDto(account);
    }

    @Transactional
    public AccountDto createAccount(String username, String nickName, String email,
                                    String password, boolean enable, boolean admin) {
        String trimmedUsername = username.trim();
        if (accountDao.get(trimmedUsername) != null) {
            throw new ConflictException("Account username already exists: " + trimmedUsername);
        }
        AccountObject account = new AccountObject(trimmedUsername)
                .setNickName(nickName != null && !nickName.isBlank() ? nickName.trim() : trimmedUsername)
                .setEmail(email != null ? email.trim() : "")
                .setPassword(password)
                .setEnable(enable);
        long id = accountDao.create(account);
        if (admin) {
            accountDao.createSystemRole(id, true);
        }
        return toDto(requireAccount(id));
    }

    @Transactional
    public AccountDto updateAccount(long accountId, String nickName, String email,
                                    Boolean enable, String newPassword, Boolean admin) {
        AccountObject existing = requireAccount(accountId);
        if (nickName != null) {
            existing.setNickName(nickName.trim());
        }
        if (email != null) {
            existing.setEmail(email.trim());
        }
        if (enable != null) {
            existing.setEnable(enable);
        }
        existing.setPassword(newPassword != null && !newPassword.isEmpty() ? newPassword : "");
        accountDao.update(existing);

        if (admin != null) {
            setSystemAdmin(accountId, admin);
        }
        return toDto(requireAccount(accountId));
    }

    @Transactional
    public void changeOwnPassword(long accountId, String currentPassword, String newPassword) {
        AccountObject existing = requireAccount(accountId);
        AccountObject confirmed = accountDao.confirmAccount(existing.getUsername(), currentPassword);
        if (confirmed == null) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        existing.setPassword(newPassword);
        accountDao.update(existing);
    }

    @Transactional
    public void deleteAccount(long accountId, long actingAccountId) {
        if (accountId == actingAccountId) {
            throw new ConflictException("Cannot delete the currently authenticated account");
        }
        requireAccount(accountId);
        accountDao.delete(accountId);
    }

    @Transactional
    public AccountDto setSystemAdmin(long accountId, boolean admin) {
        requireAccount(accountId);
        accountDao.deleteSystemRole(accountId);
        if (admin) {
            accountDao.createSystemRole(accountId, true);
        }
        return toDto(requireAccount(accountId));
    }

    @Transactional
    public AccountDto assignProjectRole(long accountId, long projectId, RoleEnum role) {
        requireAccount(accountId);
        if (projectDao.get(projectId) == null) {
            throw new ResourceNotFoundException("Project not found: " + projectId);
        }
        boolean alreadyHas = accountDao.getProjectRoles(accountId).stream()
                .anyMatch(r -> r.getProjectId() == projectId && r.getRole() == role);
        if (!alreadyHas) {
            accountDao.createProjectRole(projectId, accountId, role);
        }
        return toDto(requireAccount(accountId));
    }

    @Transactional
    public AccountDto removeProjectRole(long accountId, long projectId, RoleEnum role) {
        requireAccount(accountId);
        accountDao.deleteProjectRole(projectId, accountId, role);
        return toDto(requireAccount(accountId));
    }

    private AccountObject requireAccount(long accountId) {
        AccountObject account = accountDao.get(accountId);
        if (account == null) {
            throw new ResourceNotFoundException("Account not found: " + accountId);
        }
        return account;
    }

    private AccountDto toDto(AccountObject account) {
        SystemRole sysRole = accountDao.getSystemRole(account.getId());
        boolean isAdmin = sysRole != null && sysRole.getRole() != null
                && java.util.Arrays.stream(sysRole.getRole().split(","))
                        .anyMatch(token -> "admin".equalsIgnoreCase(token.trim()));
        List<ProjectRoleDto> roles = accountDao.getProjectRoles(account.getId()).stream()
                .filter(r -> r.getRole() != null && r.getRole() != RoleEnum.DISABLE)
                .map(this::toRoleDto)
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

    private ProjectRoleDto toRoleDto(ProjectRole role) {
        ProjectObject project = projectDao.get(role.getProjectId());
        String projectName = project != null ? project.getName() : "";
        return new ProjectRoleDto(role.getId(), role.getProjectId(), projectName, role.getRole());
    }
}
