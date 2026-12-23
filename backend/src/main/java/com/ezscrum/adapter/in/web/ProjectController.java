package com.ezscrum.adapter.in.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ezscrum.domain.enums.RoleEnum;
import com.ezscrum.infrastructure.security.EzScrumUserPrincipal;
import com.ezscrum.application.service.ProjectService;
import com.ezscrum.application.service.ProjectService.ProjectDto;
import com.ezscrum.application.service.ProjectService.ProjectMemberDto;
import com.ezscrum.application.service.ProjectService.ScrumRoleDto;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/v1/projects")
@Tag(name = "Projects", description = "Project CRUD, member role assignment, and ScrumRole permission management")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    public record CreateProjectRequest(
            @NotBlank(message = "name is required") String name,
            String comment,
            String manager,
            Long attachFileSize
    ) {
    }

    public record UpdateProjectRequest(
            String comment,
            String manager,
            Long attachFileSize
    ) {
    }

    public record AddMemberRequest(
            @Positive(message = "accountId must be positive") long accountId,
            @NotNull(message = "role is required") RoleEnum role
    ) {
    }

    public record UpdateScrumRoleRequest(
            boolean accessProductBacklog,
            boolean accessReleasePlan,
            boolean accessSprintPlan,
            boolean accessSprintBacklog,
            boolean accessTaskBoard,
            boolean accessUnplannedItem,
            boolean accessRetrospective,
            boolean readReport,
            boolean editProject
    ) {
    }

    @GetMapping
    @Operation(summary = "List projects visible to the authenticated user (admins see all)")
    public List<ProjectDto> listProjects(@AuthenticationPrincipal EzScrumUserPrincipal principal) {
        return projectService.listVisibleProjects(
                principal.isSystemAdmin(),
                principal.getProjectPermissions().keySet());
    }

    @GetMapping("/{projectId}")
    @PreAuthorize("@ezAuth.canAccessProject(#projectId)")
    @Operation(summary = "Get project details by ID")
    public ProjectDto getProject(@PathVariable long projectId) {
        return projectService.getProject(projectId);
    }

    @PostMapping
    @PreAuthorize("@ezAuth.isAdmin()")
    @Operation(summary = "Create a new project (admin only)")
    public ResponseEntity<ProjectDto> createProject(@Valid @RequestBody CreateProjectRequest req) {
        ProjectDto created = projectService.createProject(
                req.name(), req.comment(), req.manager(), req.attachFileSize());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{projectId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'editProject')")
    @Operation(summary = "Update project metadata")
    public ProjectDto updateProject(@PathVariable long projectId, @Valid @RequestBody UpdateProjectRequest req) {
        return projectService.updateProject(projectId, req.comment(), req.manager(), req.attachFileSize());
    }

    @DeleteMapping("/{projectId}")
    @PreAuthorize("@ezAuth.isAdmin()")
    @Operation(summary = "Delete a project (admin only)")
    public ResponseEntity<Void> deleteProject(@PathVariable long projectId) {
        projectService.deleteProject(projectId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{projectId}/members")
    @PreAuthorize("@ezAuth.canAccessProject(#projectId)")
    @Operation(summary = "List project members sorted alphabetically by display name")
    public List<ProjectMemberDto> listMembers(@PathVariable long projectId) {
        return projectService.listMembers(projectId);
    }

    @GetMapping("/{projectId}/workers")
    @PreAuthorize("@ezAuth.canAccessProject(#projectId)")
    @Operation(summary = "List project workers (ScrumMaster / ScrumTeam) sorted alphabetically by display name")
    public List<ProjectMemberDto> listWorkers(@PathVariable long projectId) {
        return projectService.listWorkers(projectId);
    }

    @GetMapping("/{projectId}/members/available")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'editProject')")
    @Operation(summary = "List enabled accounts not yet assigned to the project, sorted alphabetically")
    public List<ProjectMemberDto> listAvailableAccounts(@PathVariable long projectId) {
        return projectService.listAvailableAccounts(projectId);
    }

    @PostMapping("/{projectId}/members")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'editProject')")
    @Operation(summary = "Assign a role to an account in the project")
    public List<ProjectMemberDto> addMember(@PathVariable long projectId, @Valid @RequestBody AddMemberRequest req) {
        return projectService.addMemberRole(projectId, req.accountId(), req.role());
    }

    @DeleteMapping("/{projectId}/members/{accountId}/roles/{role}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'editProject')")
    @Operation(summary = "Remove a role from an account in the project")
    public ResponseEntity<Void> removeMember(@PathVariable long projectId,
                                             @PathVariable long accountId,
                                             @PathVariable RoleEnum role) {
        projectService.removeMemberRole(projectId, accountId, role);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{projectId}/scrum-roles")
    @PreAuthorize("@ezAuth.canAccessProject(#projectId)")
    @Operation(summary = "List ScrumRole permission configurations for the project")
    public List<ScrumRoleDto> listScrumRoles(@PathVariable long projectId) {
        return projectService.listScrumRoles(projectId);
    }

    @PutMapping("/{projectId}/scrum-roles/{role}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'editProject')")
    @Operation(summary = "Update a ScrumRole permission configuration")
    public ScrumRoleDto updateScrumRole(@PathVariable long projectId,
                                        @PathVariable RoleEnum role,
                                        @Valid @RequestBody UpdateScrumRoleRequest req) {
        return projectService.updateScrumRole(projectId, role, new ScrumRoleDto(
                role,
                req.accessProductBacklog(),
                req.accessReleasePlan(),
                req.accessSprintPlan(),
                req.accessSprintBacklog(),
                req.accessTaskBoard(),
                req.accessUnplannedItem(),
                req.accessRetrospective(),
                req.readReport(),
                req.editProject()
        ));
    }
}
