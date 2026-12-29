package com.ezscrum.account.application.dto;

import com.ezscrum.account.domain.enums.RoleEnum;

public record ProjectRoleDto(long id, long projectId, String projectName, RoleEnum role) {
}