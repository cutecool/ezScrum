package com.ezscrum.infrastructure.security;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.account.domain.enums.RoleEnum;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.project.domain.model.ProjectObject;
import com.ezscrum.account.domain.model.ProjectRole;
import com.ezscrum.project.domain.model.ScrumRole;
import com.ezscrum.account.domain.model.SystemRole;

/**
 * Loads {@link EzScrumUserPrincipal} by aggregating {@code account}, {@code system},
 * {@code project_role}, and {@code scrum_role}.
 */
@Service
public class EzScrumUserDetailsService implements UserDetailsService {

    private final AccountGateway accountGateway;
    private final ProjectGateway projectGateway;

    public EzScrumUserDetailsService(AccountGateway accountGateway, ProjectGateway projectGateway) {
        this.accountGateway = accountGateway;
        this.projectGateway = projectGateway;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AccountObject account = accountGateway.get(username);
        if (account == null) {
            throw new UsernameNotFoundException("User not found: " + username);
        }
        return buildPrincipal(account);
    }

    @Transactional(readOnly = true)
    public EzScrumUserPrincipal loadPrincipalByAccountId(long accountId) {
        AccountObject account = accountGateway.get(accountId);
        if (account == null) {
            return null;
        }
        return buildPrincipal(account);
    }

    public EzScrumUserPrincipal buildPrincipal(AccountObject account) {
        SystemRole systemRole = accountGateway.getSystemRole(account.getId());
        boolean isAdmin = isSystemAdmin(systemRole);

        Map<Long, ProjectPermission> permissionMap = new LinkedHashMap<>();
        List<ProjectRole> projectRoles = accountGateway.getProjectRoles(account.getId());
        for (ProjectRole pr : projectRoles) {
            RoleEnum role = pr.getRole();
            if (role == null || role == RoleEnum.DISABLE) {
                continue;
            }
            long projectId = pr.getProjectId();
            ProjectObject project = projectGateway.get(projectId);
            String projectName = project != null ? project.getName() : "";
            ScrumRole scrumRole = projectGateway.getScrumRole(projectId, projectName, role);
            if (scrumRole == null) {
                scrumRole = new ScrumRole(role);
            }
            ProjectPermission perm = ProjectPermission.fromScrumRole(projectId, role, scrumRole);
            permissionMap.merge(projectId, perm, ProjectPermission::merge);
        }

        return new EzScrumUserPrincipal(
                account.getId(),
                account.getUsername(),
                account.getNickName(),
                account.getEmail(),
                account.getPassword(),
                account.getEnable(),
                isAdmin,
                permissionMap
        );
    }

    private static boolean isSystemAdmin(SystemRole systemRole) {
        if (systemRole == null || systemRole.getRole() == null) {
            return false;
        }
        for (String token : systemRole.getRole().split(",")) {
            if ("admin".equalsIgnoreCase(token.trim())) {
                return true;
            }
        }
        return false;
    }
}
