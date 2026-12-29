package com.ezscrum.project.application.support;

import java.util.List;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.account.domain.enums.RoleEnum;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.account.domain.model.ProjectRole;
import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.project.application.dto.ProjectMemberDto;
import com.ezscrum.project.domain.model.ProjectObject;
import com.ezscrum.shared.domain.exception.ResourceNotFoundException;

public final class ProjectSupport {

    private ProjectSupport() {
    }

    public static ProjectObject requireProject(ProjectGateway projectGateway, long projectId) {
        ProjectObject project = projectGateway.get(projectId);
        if (project == null) {
            throw new ResourceNotFoundException("Project not found: " + projectId);
        }
        return project;
    }

    public static ProjectMemberDto toMemberDto(AccountGateway accountGateway, long projectId, AccountObject acc) {
        List<RoleEnum> roles = accountGateway.getProjectRoles(acc.getId()).stream()
                .filter(r -> r.getProjectId() == projectId && r.getRole() != null && r.getRole() != RoleEnum.DISABLE)
                .map(ProjectRole::getRole)
                .distinct()
                .toList();
        return new ProjectMemberDto(
                acc.getId(),
                acc.getUsername(),
                acc.getNickName(),
                acc.getDisplayName(),
                acc.getEmail(),
                acc.getEnable(),
                roles
        );
    }
}