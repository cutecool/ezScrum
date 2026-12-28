package com.ezscrum.release.adapter.in.web.bean;

import java.util.List;

import com.ezscrum.release.application.service.ReleaseService.ReleaseDto;

public record ReleaseRestBean(
        long id,
        long releaseId,
        long projectId,
        String name,
        String description,
        String startDate,
        String dueDate,
        List<Long> sprintIds,
        long createTime,
        long updateTime
) {
    public static ReleaseRestBean from(ReleaseDto dto) {
        return new ReleaseRestBean(
                dto.id(), dto.releaseId(), dto.projectId(), dto.name(), dto.description(),
                dto.startDate(), dto.dueDate(), dto.sprintIds(), dto.createTime(), dto.updateTime()
        );
    }
}