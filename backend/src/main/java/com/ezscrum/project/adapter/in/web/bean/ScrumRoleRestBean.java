package com.ezscrum.project.adapter.in.web.bean;

import com.ezscrum.account.domain.enums.RoleEnum;
import com.ezscrum.project.application.service.ProjectService.ScrumRoleDto;

public record ScrumRoleRestBean(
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
    public static ScrumRoleRestBean from(ScrumRoleDto dto) {
        return new ScrumRoleRestBean(
                dto.role(), dto.accessProductBacklog(), dto.accessReleasePlan(),
                dto.accessSprintPlan(), dto.accessSprintBacklog(), dto.accessTaskBoard(),
                dto.accessUnplannedItem(), dto.accessRetrospective(), dto.readReport(), dto.editProject()
        );
    }
}