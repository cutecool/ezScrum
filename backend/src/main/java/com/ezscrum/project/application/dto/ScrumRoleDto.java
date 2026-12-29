package com.ezscrum.project.application.dto;

import com.ezscrum.account.domain.enums.RoleEnum;
import com.ezscrum.project.domain.model.ScrumRole;

public record ScrumRoleDto(
        RoleEnum role,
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
    public static ScrumRoleDto from(RoleEnum role, ScrumRole sr) {
        return new ScrumRoleDto(
                role,
                Boolean.TRUE.equals(sr.getAccessProductBacklog()),
                Boolean.TRUE.equals(sr.getAccessReleasePlan()),
                Boolean.TRUE.equals(sr.getAccessSprintPlan()),
                Boolean.TRUE.equals(sr.getAccessSprintBacklog()),
                Boolean.TRUE.equals(sr.getAccessTaskBoard()),
                Boolean.TRUE.equals(sr.getAccessUnplannedItem()),
                Boolean.TRUE.equals(sr.getAccessRetrospective()),
                Boolean.TRUE.equals(sr.getReadReport()),
                Boolean.TRUE.equals(sr.getEditProject())
        );
    }
}