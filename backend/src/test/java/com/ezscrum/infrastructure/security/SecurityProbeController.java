package com.ezscrum.infrastructure.security;

import java.util.Map;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Test-only controller verifying {@code @PreAuthorize} method security expressions
 * across system admin and project-scoped Scrum roles.
 */
@RestController
@RequestMapping("/api/v1/test-security")
class SecurityProbeController {

    @GetMapping("/admin-only")
    @PreAuthorize("@ezAuth.isAdmin()")
    Map<String, Object> adminOnly() {
        return Map.of("ok", true, "scope", "admin");
    }

    @GetMapping("/projects/{projectId}/access")
    @PreAuthorize("@ezAuth.canAccessProject(#projectId)")
    Map<String, Object> projectAccess(@PathVariable long projectId) {
        return Map.of("ok", true, "projectId", projectId, "scope", "access");
    }

    @GetMapping("/projects/{projectId}/backlog")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'productBacklog')")
    Map<String, Object> projectBacklog(@PathVariable long projectId) {
        return Map.of("ok", true, "projectId", projectId, "scope", "productBacklog");
    }

    @GetMapping("/projects/{projectId}/edit")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'editProject')")
    Map<String, Object> editProject(@PathVariable long projectId) {
        return Map.of("ok", true, "projectId", projectId, "scope", "editProject");
    }

    @GetMapping("/projects/{projectId}/report")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'report')")
    Map<String, Object> readReport(@PathVariable long projectId) {
        return Map.of("ok", true, "projectId", projectId, "scope", "report");
    }
}
