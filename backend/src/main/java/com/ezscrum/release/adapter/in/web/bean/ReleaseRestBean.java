package com.ezscrum.release.adapter.in.web.bean;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

import com.ezscrum.release.application.service.ReleaseService.ReleaseDto;

public record ReleaseRestBean(
        @JsonProperty("Id") long id,
        @JsonProperty("ReleaseId") long releaseId,
        @JsonProperty("ProjectId") long projectId,
        @JsonProperty("Name") String name,
        @JsonProperty("Description") String description,
        @JsonProperty("StartDate") String startDate,
        @JsonProperty("DueDate") String dueDate,
        @JsonProperty("SprintIds") List<Long> sprintIds,
        @JsonProperty("CreateTime") long createTime,
        @JsonProperty("UpdateTime") long updateTime
) {
    public static ReleaseRestBean from(ReleaseDto dto) {
        return new ReleaseRestBean(
                dto.id(), dto.releaseId(), dto.projectId(), dto.name(), dto.description(),
                dto.startDate(), dto.dueDate(), dto.sprintIds(), dto.createTime(), dto.updateTime()
        );
    }
}