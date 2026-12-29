package com.ezscrum.story.application.support;

import java.util.List;

import com.ezscrum.attachfile.adapter.out.persistence.AttachFileDao;
import com.ezscrum.attachfile.application.dto.AttachFileDto;
import com.ezscrum.attachfile.domain.model.AttachFileObject;
import com.ezscrum.shared.domain.exception.DaoCheckException;
import com.ezscrum.shared.domain.exception.ResourceNotFoundException;
import com.ezscrum.story.adapter.out.persistence.StoryDao;
import com.ezscrum.story.application.dto.StoryDto;
import com.ezscrum.story.domain.model.StoryObject;
import com.ezscrum.tag.adapter.out.persistence.TagDao;
import com.ezscrum.tag.application.dto.TagDto;
import com.ezscrum.tag.domain.model.TagObject;

public final class StorySupport {

    private StorySupport() {
    }

    public static StoryObject requireStory(StoryDao storyDao, long projectId, long storyId) {
        try {
            StoryObject story = storyDao.get(storyId);
            if (story == null || story.getProjectId() != projectId) {
                throw new ResourceNotFoundException("Story not found: " + storyId);
            }
            return story;
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to load story: " + e.getMessage(), e);
        }
    }

    public static StoryDto loadStoryDto(StoryDao storyDao, TagDao tagDao, AttachFileDao attachFileDao,
                                        long projectId, long storyId) {
        StoryObject story = requireStory(storyDao, projectId, storyId);
        try {
            List<TagObject> tags = tagDao.getTagsOfStory(story.getId());
            List<AttachFileObject> files = attachFileDao.getAttachFilesByStoryId(story.getId());
            return toDto(story, tags, files);
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to load story details: " + e.getMessage(), e);
        }
    }

    public static StoryDto toDto(StoryObject s, List<TagObject> tags, List<AttachFileObject> files) {
        return new StoryDto(
                s.getId(),
                s.getStoryId(),
                s.getProjectId(),
                s.getSprintId(),
                s.getName(),
                s.getStatus(),
                s.getStatus() == StoryObject.STATUS_DONE ? "done" : "new",
                s.getEstimate(),
                s.getImportance(),
                s.getValue(),
                s.getNotes(),
                s.getHowToDemo(),
                s.getCreateTime(),
                s.getUpdateTime(),
                tags.stream().map(TagDto::from).toList(),
                files.stream().map(AttachFileDto::from).toList()
        );
    }
}