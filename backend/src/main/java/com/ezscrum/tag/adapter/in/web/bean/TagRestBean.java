package com.ezscrum.tag.adapter.in.web.bean;

import com.ezscrum.tag.application.service.TagService.TagDto;

public record TagRestBean(long id, long viewId, long projectId, String name, long createTime, long updateTime) {
    public static TagRestBean from(TagDto dto) {
        return new TagRestBean(dto.id(), dto.viewId(), dto.projectId(), dto.name(), dto.createTime(), dto.updateTime());
    }
}