package com.ezscrum.infrastructure.security;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.ezscrum.account.domain.enums.RoleEnum;

public class EzScrumUserPrincipal implements UserDetails {

    private final long accountId;
    private final String username;
    private final String nickName;
    private final String email;
    private final String password;
    private final boolean enabled;
    private final boolean systemAdmin;
    private final Map<Long, ProjectPermission> projectPermissions;
    private final List<GrantedAuthority> authorities;

    public EzScrumUserPrincipal(long accountId,
                                String username,
                                String nickName,
                                String email,
                                String password,
                                boolean enabled,
                                boolean systemAdmin,
                                Map<Long, ProjectPermission> projectPermissions) {
        this.accountId = accountId;
        this.username = username;
        this.nickName = nickName;
        this.email = email;
        this.password = password;
        this.enabled = enabled;
        this.systemAdmin = systemAdmin;
        this.projectPermissions = projectPermissions == null
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(projectPermissions);

        List<GrantedAuthority> auths = new ArrayList<>();
        auths.add(new SimpleGrantedAuthority("ROLE_USER"));
        if (systemAdmin) {
            auths.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
        }
        for (ProjectPermission perm : this.projectPermissions.values()) {
            for (RoleEnum role : perm.roles()) {
                auths.add(new SimpleGrantedAuthority("PROJECT_" + perm.projectId() + "_" + role.name()));
            }
        }
        this.authorities = Collections.unmodifiableList(auths);
    }

    public long getAccountId() {
        return accountId;
    }

    public String getNickName() {
        return nickName;
    }

    public String getEmail() {
        return email;
    }

    public boolean isSystemAdmin() {
        return systemAdmin;
    }

    public Map<Long, ProjectPermission> getProjectPermissions() {
        return projectPermissions;
    }

    public boolean hasProjectAccess(long projectId) {
        if (systemAdmin) {
            return true;
        }
        ProjectPermission perm = projectPermissions.get(projectId);
        return perm != null && !perm.roles().isEmpty();
    }

    public boolean hasProjectPermission(long projectId, String permission) {
        if (systemAdmin) {
            return true;
        }
        ProjectPermission perm = projectPermissions.get(projectId);
        return perm != null && perm.hasPermission(permission);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
