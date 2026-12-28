package com.ezscrum.tag.adapter.in.web.bean;

import com.fasterxml.jackson.annotation.JsonProperty;

import com.ezscrum.tag.application.service.TagService.TagDto;

public record TagRestBean(
        @JsonProperty("Id") long id,
        @JsonProperty("ViewId") long viewId,
        @JsonProperty("ProjectId") long projectId,
        @JsonProperty("Name") String name,
        @JsonProperty("CreateTime") long createTime,
        @JsonProperty("UpdateTime") long updateTime
) {
    public static TagRestBean from(TagDto dto) {
        return new TagRestBean(dto.id(), dto.viewId(), dto.projectId(), dto.name(), dto.createTime(), dto.updateTime());
    }
}