package com.ezscrum.project.adapter.in.web;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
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

import com.ezscrum.account.domain.enums.RoleEnum;
import com.ezscrum.infrastructure.security.EzScrumUserPrincipal;
import com.ezscrum.project.adapter.in.web.bean.ProjectMemberRestBean;
import com.ezscrum.project.adapter.in.web.bean.ProjectRestBean;
import com.ezscrum.project.adapter.in.web.bean.ScrumRoleRestBean;
import com.ezscrum.project.application.service.ProjectService.ProjectDto;
import com.ezscrum.project.application.service.ProjectService.ProjectMemberDto;
import com.ezscrum.project.application.service.ProjectService.ScrumRoleDto;
import com.ezscrum.project.application.usecase.AddProjectMemberUseCase;
import com.ezscrum.project.application.usecase.CreateProjectUseCase;
import com.ezscrum.project.application.usecase.DeleteProjectUseCase;
import com.ezscrum.project.application.usecase.GetProjectUseCase;
import com.ezscrum.project.application.usecase.ListAvailableAccountsUseCase;
import com.ezscrum.project.application.usecase.ListProjectMembersUseCase;
import com.ezscrum.project.application.usecase.ListProjectWorkersUseCase;
import com.ezscrum.project.application.usecase.ListScrumRolesUseCase;
import com.ezscrum.project.application.usecase.ListVisibleProjectsUseCase;
import com.ezscrum.project.application.usecase.RemoveProjectMemberUseCase;
import com.ezscrum.project.application.usecase.UpdateProjectUseCase;
import com.ezscrum.project.application.usecase.UpdateScrumRoleUseCase;
import com.ezscrum.shared.adapter.in.web.response.ApiResponseRestBean;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/v1/projects")
@Tag(name = "Projects", description = "Project CRUD, member role assignment, and ScrumRole permission management")
public class ProjectController {

    @Autowired private ListVisibleProjectsUseCase listVisibleProjectsUseCase;
    @Autowired private GetProjectUseCase getProjectUseCase;
    @Autowired private CreateProjectUseCase createProjectUseCase;
    @Autowired private UpdateProjectUseCase updateProjectUseCase;
    @Autowired private DeleteProjectUseCase deleteProjectUseCase;
    @Autowired private ListProjectMembersUseCase listProjectMembersUseCase;
    @Autowired private ListProjectWorkersUseCase listProjectWorkersUseCase;
    @Autowired private ListAvailableAccountsUseCase listAvailableAccountsUseCase;
    @Autowired private AddProjectMemberUseCase addProjectMemberUseCase;
    @Autowired private RemoveProjectMemberUseCase removeProjectMemberUseCase;
    @Autowired private ListScrumRolesUseCase listScrumRolesUseCase;
    @Autowired private UpdateScrumRoleUseCase updateScrumRoleUseCase;

    public record CreateProjectRequest(@NotBlank(message = "name is required") String name, String comment, String manager, Long attachFileSize) {}
    public record UpdateProjectRequest(String comment, String manager, Long attachFileSize) {}
    public record AddMemberRequest(@Positive(message = "accountId must be positive") long accountId, @NotNull(message = "role is required") RoleEnum role) {}
    public record UpdateScrumRoleRequest(boolean accessProductBacklog, boolean accessReleasePlan, boolean accessSprintPlan, boolean accessSprintBacklog, boolean accessTaskBoard, boolean accessUnplannedItem, boolean accessRetrospective, boolean readReport, boolean editProject) {}

    @GetMapping
    public ApiResponseRestBean<List<ProjectRestBean>> listProjects(@AuthenticationPrincipal EzScrumUserPrincipal principal) throws UsecaseException {
        ResultOutput<List<ProjectDto>> output = new ResultOutput<>();
        listVisibleProjectsUseCase.execute(new ListVisibleProjectsUseCase.Input(principal.isSystemAdmin(), principal.getProjectPermissions().keySet()), output);
        return ApiResponseRestBean.ok(output.getResult().stream().map(ProjectRestBean::from).toList());
    }

    @GetMapping("/{projectId}")
    @PreAuthorize("@ezAuth.canAccessProject(#projectId)")
    public ApiResponseRestBean<ProjectRestBean> getProject(@PathVariable long projectId) throws UsecaseException {
        ResultOutput<ProjectDto> output = new ResultOutput<>();
        getProjectUseCase.execute(new GetProjectUseCase.Input(projectId), output);
        return ApiResponseRestBean.ok(ProjectRestBean.from(output.getResult()));
    }

    @PostMapping
    @PreAuthorize("@ezAuth.isAdmin()")
    public ResponseEntity<ApiResponseRestBean<ProjectRestBean>> createProject(@Valid @RequestBody CreateProjectRequest req) throws UsecaseException {
        ResultOutput<ProjectDto> output = new ResultOutput<>();
        createProjectUseCase.execute(new CreateProjectUseCase.Input(req.name(), req.comment(), req.manager(), req.attachFileSize()), output);
        ProjectRestBean bean = ProjectRestBean.from(output.getResult());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponseRestBean.created(bean, bean.id()));
    }

    @PutMapping("/{projectId}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'editProject')")
    public ApiResponseRestBean<ProjectRestBean> updateProject(@PathVariable long projectId, @Valid @RequestBody UpdateProjectRequest req) throws UsecaseException {
        ResultOutput<ProjectDto> output = new ResultOutput<>();
        updateProjectUseCase.execute(new UpdateProjectUseCase.Input(projectId, req.comment(), req.manager(), req.attachFileSize()), output);
        return ApiResponseRestBean.ok(ProjectRestBean.from(output.getResult()));
    }

    @DeleteMapping("/{projectId}")
    @PreAuthorize("@ezAuth.isAdmin()")
    public ResponseEntity<Void> deleteProject(@PathVariable long projectId) throws UsecaseException {
        deleteProjectUseCase.execute(new DeleteProjectUseCase.Input(projectId), VoidOutput.INSTANCE);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{projectId}/members")
    @PreAuthorize("@ezAuth.canAccessProject(#projectId)")
    public ApiResponseRestBean<List<ProjectMemberRestBean>> listMembers(@PathVariable long projectId) throws UsecaseException {
        ResultOutput<List<ProjectMemberDto>> output = new ResultOutput<>();
        listProjectMembersUseCase.execute(new ListProjectMembersUseCase.Input(projectId), output);
        return ApiResponseRestBean.ok(output.getResult().stream().map(ProjectMemberRestBean::from).toList());
    }

    @GetMapping("/{projectId}/workers")
    @PreAuthorize("@ezAuth.canAccessProject(#projectId)")
    public ApiResponseRestBean<List<ProjectMemberRestBean>> listWorkers(@PathVariable long projectId) throws UsecaseException {
        ResultOutput<List<ProjectMemberDto>> output = new ResultOutput<>();
        listProjectWorkersUseCase.execute(new ListProjectWorkersUseCase.Input(projectId), output);
        return ApiResponseRestBean.ok(output.getResult().stream().map(ProjectMemberRestBean::from).toList());
    }

    @GetMapping("/{projectId}/members/available")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'editProject')")
    public ApiResponseRestBean<List<ProjectMemberRestBean>> listAvailableAccounts(@PathVariable long projectId) throws UsecaseException {
        ResultOutput<List<ProjectMemberDto>> output = new ResultOutput<>();
        listAvailableAccountsUseCase.execute(new ListAvailableAccountsUseCase.Input(projectId), output);
        return ApiResponseRestBean.ok(output.getResult().stream().map(ProjectMemberRestBean::from).toList());
    }

    @PostMapping("/{projectId}/members")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'editProject')")
    public ApiResponseRestBean<List<ProjectMemberRestBean>> addMember(@PathVariable long projectId, @Valid @RequestBody AddMemberRequest req) throws UsecaseException {
        ResultOutput<List<ProjectMemberDto>> output = new ResultOutput<>();
        addProjectMemberUseCase.execute(new AddProjectMemberUseCase.Input(projectId, req.accountId(), req.role()), output);
        return ApiResponseRestBean.ok(output.getResult().stream().map(ProjectMemberRestBean::from).toList());
    }

    @DeleteMapping("/{projectId}/members/{accountId}/roles/{role}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'editProject')")
    public ResponseEntity<Void> removeMember(@PathVariable long projectId, @PathVariable long accountId, @PathVariable RoleEnum role) throws UsecaseException {
        removeProjectMemberUseCase.execute(new RemoveProjectMemberUseCase.Input(projectId, accountId, role), VoidOutput.INSTANCE);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{projectId}/scrum-roles")
    @PreAuthorize("@ezAuth.canAccessProject(#projectId)")
    public ApiResponseRestBean<List<ScrumRoleRestBean>> listScrumRoles(@PathVariable long projectId) throws UsecaseException {
        ResultOutput<List<ScrumRoleDto>> output = new ResultOutput<>();
        listScrumRolesUseCase.execute(new ListScrumRolesUseCase.Input(projectId), output);
        return ApiResponseRestBean.ok(output.getResult().stream().map(ScrumRoleRestBean::from).toList());
    }

    @PutMapping("/{projectId}/scrum-roles/{role}")
    @PreAuthorize("@ezAuth.hasProjectPermission(#projectId, 'editProject')")
    public ApiResponseRestBean<ScrumRoleRestBean> updateScrumRole(@PathVariable long projectId, @PathVariable RoleEnum role, @Valid @RequestBody UpdateScrumRoleRequest req) throws UsecaseException {
        ResultOutput<ScrumRoleDto> output = new ResultOutput<>();
        updateScrumRoleUseCase.execute(new UpdateScrumRoleUseCase.Input(projectId, role, new ScrumRoleDto(
                role, req.accessProductBacklog(), req.accessReleasePlan(), req.accessSprintPlan(),
                req.accessSprintBacklog(), req.accessTaskBoard(), req.accessUnplannedItem(),
                req.accessRetrospective(), req.readReport(), req.editProject())), output);
        return ApiResponseRestBean.ok(ScrumRoleRestBean.from(output.getResult()));
    }
}