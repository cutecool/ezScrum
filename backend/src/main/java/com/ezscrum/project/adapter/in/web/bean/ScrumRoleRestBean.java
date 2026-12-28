package com.ezscrum.project.adapter.in.web.bean;

import com.fasterxml.jackson.annotation.JsonProperty;

import com.ezscrum.account.domain.enums.RoleEnum;
import com.ezscrum.project.application.service.ProjectService.ScrumRoleDto;

public record ScrumRoleRestBean(
        @JsonProperty("Role") RoleEnum role,
        @JsonProperty("AccessProductBacklog") boolean accessProductBacklog,
        @JsonProperty("AccessReleasePlan") boolean accessReleasePlan,
        @JsonProperty("AccessSprintPlan") boolean accessSprintPlan,
        @JsonProperty("AccessSprintBacklog") boolean accessSprintBacklog,
        @JsonProperty("AccessTaskBoard") boolean accessTaskBoard,
        @JsonProperty("AccessUnplannedItem") boolean accessUnplannedItem,
        @JsonProperty("AccessRetrospective") boolean accessRetrospective,
        @JsonProperty("ReadReport") boolean readReport,
        @JsonProperty("EditProject") boolean editProject
) {
    public static ScrumRoleRestBean from(ScrumRoleDto dto) {
        return new ScrumRoleRestBean(
                dto.role(), dto.accessProductBacklog(), dto.accessReleasePlan(),
                dto.accessSprintPlan(), dto.accessSprintBacklog(), dto.accessTaskBoard(),
                dto.accessUnplannedItem(), dto.accessRetrospective(), dto.readReport(), dto.editProject()
        );
    }
}