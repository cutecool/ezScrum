package com.ezscrum.story.application.dto;

import java.util.List;

import com.ezscrum.attachfile.application.dto.AttachFileDto;
import com.ezscrum.tag.application.dto.TagDto;

public record StoryDto(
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
        List<TagDto> tags,
        List<AttachFileDto> attachFiles
) {
}