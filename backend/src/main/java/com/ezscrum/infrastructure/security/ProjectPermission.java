package com.ezscrum.infrastructure.security;

import java.util.Set;

import com.ezscrum.account.domain.enums.RoleEnum;
import com.ezscrum.project.domain.model.ScrumRole;

public record ProjectPermission(
        long projectId,
        Set<RoleEnum> roles,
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
    public static ProjectPermission fromScrumRole(long projectId, RoleEnum role, ScrumRole scrumRole) {
        return new ProjectPermission(
                projectId,
                Set.of(role),
                Boolean.TRUE.equals(scrumRole.getAccessProductBacklog()),
                Boolean.TRUE.equals(scrumRole.getAccessReleasePlan()),
                Boolean.TRUE.equals(scrumRole.getAccessSprintPlan()),
                Boolean.TRUE.equals(scrumRole.getAccessSprintBacklog()),
                Boolean.TRUE.equals(scrumRole.getAccessTaskBoard()),
                Boolean.TRUE.equals(scrumRole.getAccessUnplannedItem()),
                Boolean.TRUE.equals(scrumRole.getAccessRetrospective()),
                Boolean.TRUE.equals(scrumRole.getReadReport()),
                Boolean.TRUE.equals(scrumRole.getEditProject())
        );
    }

    public ProjectPermission merge(ProjectPermission other) {
        java.util.EnumSet<RoleEnum> mergedRoles = java.util.EnumSet.noneOf(RoleEnum.class);
        mergedRoles.addAll(this.roles);
        mergedRoles.addAll(other.roles);
        return new ProjectPermission(
                this.projectId,
                Set.copyOf(mergedRoles),
                this.accessProductBacklog || other.accessProductBacklog,
                this.accessReleasePlan || other.accessReleasePlan,
                this.accessSprintPlan || other.accessSprintPlan,
                this.accessSprintBacklog || other.accessSprintBacklog,
                this.accessTaskBoard || other.accessTaskBoard,
                this.accessUnplannedItem || other.accessUnplannedItem,
                this.accessRetrospective || other.accessRetrospective,
                this.readReport || other.readReport,
                this.editProject || other.editProject
        );
    }

    public boolean hasPermission(String permission) {
        if (permission == null) {
            return false;
        }
        return switch (permission) {
            case "productBacklog" -> accessProductBacklog;
            case "releasePlan" -> accessReleasePlan;
            case "sprintPlan" -> accessSprintPlan;
            case "sprintBacklog" -> accessSprintBacklog;
            case "taskboard" -> accessTaskBoard;
            case "unplanned" -> accessUnplannedItem;
            case "retrospective" -> accessRetrospective;
            case "report" -> readReport;
            case "editProject" -> editProject;
            default -> false;
        };
    }
}
