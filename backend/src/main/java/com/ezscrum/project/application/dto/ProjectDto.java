package com.ezscrum.project.application.dto;

import com.ezscrum.project.domain.model.ProjectObject;

public record ProjectDto(
        long id,
        String name,
        String comment,
        String manager,
        long attachFileSize,
        long createTime,
        long updateTime
) {
    public static ProjectDto from(ProjectObject p) {
        return new ProjectDto(
                p.getId(),
                p.getName(),
                p.getComment(),
                p.getManager(),
                p.getAttachFileSize(),
                p.getCreateTime(),
                p.getUpdateTime()
        );
    }
}