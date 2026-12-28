package com.ezscrum.project.adapter.in.web.bean;

import com.fasterxml.jackson.annotation.JsonProperty;

import com.ezscrum.project.application.service.ProjectService.ProjectDto;

public record ProjectRestBean(
        @JsonProperty("Id") long id,
        @JsonProperty("Name") String name,
        @JsonProperty("Comment") String comment,
        @JsonProperty("Manager") String manager,
        @JsonProperty("AttachFileSize") long attachFileSize,
        @JsonProperty("CreateTime") long createTime,
        @JsonProperty("UpdateTime") long updateTime
) {
    public static ProjectRestBean from(ProjectDto dto) {
        return new ProjectRestBean(
                dto.id(), dto.name(), dto.comment(), dto.manager(),
                dto.attachFileSize(), dto.createTime(), dto.updateTime()
        );
    }
}