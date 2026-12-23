package com.ezscrum.infrastructure.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * SpEL authorization helper usable in {@code @PreAuthorize} expressions across REST and MCP layers.
 * Example: {@code @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog')")}.
 */
@Component("ezAuth")
public class ProjectPermissionEvaluator {

    public boolean isAdmin() {
        EzScrumUserPrincipal principal = currentPrincipal();
        return principal != null && principal.isSystemAdmin();
    }

    public boolean canAccessProject(long projectId) {
        EzScrumUserPrincipal principal = currentPrincipal();
        return principal != null && principal.hasProjectAccess(projectId);
    }

    public boolean hasProjectPermission(long projectId, String permission) {
        EzScrumUserPrincipal principal = currentPrincipal();
        return principal != null && principal.hasProjectPermission(projectId, permission);
    }

    private EzScrumUserPrincipal currentPrincipal() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return null;
        }
        Object principal = auth.getPrincipal();
        if (principal instanceof EzScrumUserPrincipal userPrincipal) {
            return userPrincipal;
        }
        return null;
    }
}
