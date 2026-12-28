package com.ezscrum.story.adapter.in.web.bean;

import java.util.List;

import com.ezscrum.attachfile.adapter.in.web.bean.AttachFileRestBean;
import com.ezscrum.story.application.service.StoryService.StoryDto;
import com.ezscrum.tag.adapter.in.web.bean.TagRestBean;

public record StoryRestBean(
        long id,
        long storyId,
        long projectId,
        Long sprintId,
        String name,
        int status,
        String statusLabel,
        int estimate,
        int importance,
        int value,
        String notes,
        String howToDemo,
        long createTime,
        long updateTime,
        List<TagRestBean> tags,
        List<AttachFileRestBean> attachFiles
) {
    public static StoryRestBean from(StoryDto dto) {
        return new StoryRestBean(
                dto.id(), dto.storyId(), dto.projectId(), dto.sprintId(), dto.name(),
                dto.status(), dto.statusLabel(), dto.estimate(), dto.importance(), dto.value(),
                dto.notes(), dto.howToDemo(), dto.createTime(), dto.updateTime(),
                dto.tags().stream().map(TagRestBean::from).toList(),
                dto.attachFiles().stream().map(AttachFileRestBean::from).toList()
        );
    }
}