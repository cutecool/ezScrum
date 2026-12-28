package com.ezscrum.retrospective.adapter.in.web.bean;

import com.ezscrum.retrospective.application.service.RetrospectiveService.RetrospectiveDto;

public record RetrospectiveRestBean(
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
    public static RetrospectiveRestBean from(RetrospectiveDto dto) {
        return new RetrospectiveRestBean(
                dto.id(), dto.retrospectiveId(), dto.projectId(), dto.sprintId(),
                dto.name(), dto.description(), dto.type(), dto.status(),
                dto.createTime(), dto.updateTime()
        );
    }
}