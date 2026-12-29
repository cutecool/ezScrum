package com.ezscrum.tag.application.dto;

import com.ezscrum.tag.domain.model.TagObject;

public record TagDto(long id, long viewId, long projectId, String name, long createTime, long updateTime) {
    public static TagDto from(TagObject tag) {
        return new TagDto(
                tag.getObjectId(),
                tag.getViewId(),
                tag.getProjectId(),
                tag.getName(),
                tag.getCreateTime(),
                tag.getUpdateTime()
        );
    }
}