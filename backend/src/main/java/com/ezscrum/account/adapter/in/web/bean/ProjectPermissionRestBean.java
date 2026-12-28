package com.ezscrum.account.adapter.in.web.bean;

import java.util.Set;

import com.ezscrum.account.domain.enums.RoleEnum;
import com.ezscrum.infrastructure.security.ProjectPermission;
import com.fasterxml.jackson.annotation.JsonProperty;

public record ProjectPermissionRestBean(
        @JsonProperty("ProjectId") long projectId,
        @JsonProperty("Roles") Set<RoleEnum> roles,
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
    public static ProjectPermissionRestBean from(ProjectPermission perm) {
        return new ProjectPermissionRestBean(
                perm.projectId(),
                perm.roles(),
                perm.accessProductBacklog(),
                perm.accessReleasePlan(),
                perm.accessSprintPlan(),
                perm.accessSprintBacklog(),
                perm.accessTaskBoard(),
                perm.accessUnplannedItem(),
                perm.accessRetrospective(),
                perm.readReport(),
                perm.editProject()
        );
    }
}