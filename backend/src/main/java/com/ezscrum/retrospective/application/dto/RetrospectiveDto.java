package com.ezscrum.retrospective.application.dto;

import com.ezscrum.retrospective.domain.model.RetrospectiveObject;

public record RetrospectiveDto(
        long id,
        long retrospectiveId,
        long projectId,
        long sprintId,
        String name,
        String description,
        String type,
        String status,
        long createTime,
        long updateTime
) {
    public static RetrospectiveDto from(RetrospectiveObject r) {
        return new RetrospectiveDto(
                r.getId(),
                r.getRetrospectiveId(),
                r.getProjectId(),
                r.getSprintId(),
                r.getName(),
                r.getDescription(),
                r.getType(),
                r.getStatus(),
                r.getCreateTime(),
                r.getUpdateTime()
        );
    }
}