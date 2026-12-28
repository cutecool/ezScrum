package com.ezscrum.project.adapter.in.web.bean;

import com.ezscrum.project.application.service.ProjectService.ProjectDto;

public record ProjectRestBean(
        long id,
        String name,
        String comment,
        String manager,
        long attachFileSize,
        long createTime,
        long updateTime
) {
    public static ProjectRestBean from(ProjectDto dto) {
        return new ProjectRestBean(
                dto.id(), dto.name(), dto.comment(), dto.manager(),
                dto.attachFileSize(), dto.createTime(), dto.updateTime()
        );
    }
}