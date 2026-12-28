package com.ezscrum.retrospective.adapter.in.web.bean;

import com.fasterxml.jackson.annotation.JsonProperty;

import com.ezscrum.retrospective.application.service.RetrospectiveService.RetrospectiveDto;

public record RetrospectiveRestBean(
        @JsonProperty("Id") long id,
        @JsonProperty("RetrospectiveId") long retrospectiveId,
        @JsonProperty("ProjectId") long projectId,
        @JsonProperty("SprintId") long sprintId,
        @JsonProperty("Name") String name,
        @JsonProperty("Description") String description,
        @JsonProperty("Type") String type,
        @JsonProperty("Status") String status,
        @JsonProperty("CreateTime") long createTime,
        @JsonProperty("UpdateTime") long updateTime
) {
    public static RetrospectiveRestBean from(RetrospectiveDto dto) {
        return new RetrospectiveRestBean(
                dto.id(), dto.retrospectiveId(), dto.projectId(), dto.sprintId(),
                dto.name(), dto.description(), dto.type(), dto.status(),
                dto.createTime(), dto.updateTime()
        );
    }
}