package com.ezscrum.story.adapter.in.web.bean;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

import com.ezscrum.attachfile.adapter.in.web.bean.AttachFileRestBean;
import com.ezscrum.story.application.service.StoryService.StoryDto;
import com.ezscrum.tag.adapter.in.web.bean.TagRestBean;

public record StoryRestBean(
        @JsonProperty("Id") long id,
        @JsonProperty("StoryId") long storyId,
        @JsonProperty("ProjectId") long projectId,
        @JsonProperty("SprintId") Long sprintId,
        @JsonProperty("Name") String name,
        @JsonProperty("Status") int status,
        @JsonProperty("StatusLabel") String statusLabel,
        @JsonProperty("Estimate") int estimate,
        @JsonProperty("Importance") int importance,
        @JsonProperty("Value") int value,
        @JsonProperty("Notes") String notes,
        @JsonProperty("HowToDemo") String howToDemo,
        @JsonProperty("CreateTime") long createTime,
        @JsonProperty("UpdateTime") long updateTime,
        @JsonProperty("Tags") List<TagRestBean> tags,
        @JsonProperty("AttachFiles") List<AttachFileRestBean> attachFiles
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