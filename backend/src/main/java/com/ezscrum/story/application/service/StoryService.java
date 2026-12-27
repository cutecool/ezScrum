package com.ezscrum.story.application.service;

import com.ezscrum.history.application.service.HistoryService;
import com.ezscrum.project.application.service.ProjectService;
import com.ezscrum.tag.application.service.TagService;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.attachfile.adapter.out.persistence.AttachFileDao;
import com.ezscrum.story.adapter.out.persistence.StoryDao;
import com.ezscrum.tag.adapter.out.persistence.TagDao;
import com.ezscrum.history.domain.enums.HistoryType;
import com.ezscrum.shared.domain.enums.IssueType;
import com.ezscrum.shared.domain.exception.DaoCheckException;
import com.ezscrum.attachfile.domain.model.AttachFileObject;
import com.ezscrum.story.domain.model.StoryObject;
import com.ezscrum.tag.domain.model.TagObject;
import com.ezscrum.attachfile.application.service.AttachFileService.AttachFileDto;
import com.ezscrum.tag.application.service.TagService.TagDto;
import com.ezscrum.shared.domain.exception.ResourceNotFoundException;

@Service
public class StoryService {

    private final StoryDao storyDao;
    private final TagDao tagDao;
    private final AttachFileDao attachFileDao;
    private final ProjectService projectService;
    private final TagService tagService;
    private final HistoryService historyService;

    public StoryService(StoryDao storyDao,
                        TagDao tagDao,
                        AttachFileDao attachFileDao,
                        ProjectService projectService,
                        TagService tagService,
                        HistoryService historyService) {
        this.storyDao = storyDao;
        this.tagDao = tagDao;
        this.attachFileDao = attachFileDao;
        this.projectService = projectService;
        this.tagService = tagService;
        this.historyService = historyService;
    }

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

    @Transactional(readOnly = true)
    public List<StoryDto> listStories(long projectId, Long sprintId, Boolean unassignedOnly) {
        projectService.requireProject(projectId);
        try {
            List<StoryObject> stories;
            if (Boolean.TRUE.equals(unassignedOnly)) {
                stories = storyDao.getStoriesWithoutSprint(projectId);
            } else if (sprintId != null && sprintId > 0) {
                stories = storyDao.getStoriesBySprintId(sprintId).stream()
                        .filter(s -> s.getProjectId() == projectId)
                        .toList();
            } else {
                stories = storyDao.getStoriesByProjectId(projectId);
            }
            Map<Long, List<TagObject>> tagsByStory = tagDao.getTagsGroupedByStoryId(projectId);
            Map<Long, List<AttachFileObject>> filesByStory = attachFileDao.getStoryAttachFilesGroupedByStoryId(projectId);
            return stories.stream()
                    .map(s -> toDto(
                            s,
                            tagsByStory.getOrDefault(s.getId(), List.of()),
                            filesByStory.getOrDefault(s.getId(), List.of())))
                    .toList();
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to list stories: " + e.getMessage(), e);
        }
    }

    @Transactional(readOnly = true)
    public StoryDto getStory(long projectId, long storyId) {
        StoryObject story = requireStory(projectId, storyId);
        try {
            List<TagObject> tags = tagDao.getTagsOfStory(story.getId());
            List<AttachFileObject> files = attachFileDao.getAttachFilesByStoryId(story.getId());
            return toDto(story, tags, files);
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to load story details: " + e.getMessage(), e);
        }
    }

    @Transactional
    public StoryDto createStory(long projectId, String name, Integer estimate, Integer importance,
                                Integer value, String notes, String howToDemo, Long sprintId,
                                List<Long> tagIds, long actingAccountId) {
        projectService.requireProject(projectId);
        StoryObject story = new StoryObject()
                .setProjectId(projectId)
                .setName(name.trim())
                .setStatus(StoryObject.STATUS_UNCHECK)
                .setEstimate(estimate != null ? estimate : 0)
                .setImportance(importance != null ? importance : 0)
                .setValue(value != null ? value : 0)
                .setNotes(notes != null ? notes : "")
                .setHowToDemo(howToDemo != null ? howToDemo : "")
                .setSprintId(sprintId != null && sprintId > 0 ? sprintId : null);
        try {
            long id = storyDao.create(story);
            StoryObject created = requireStory(projectId, id);
            historyService.record(projectId, id, IssueType.STORY, HistoryType.CREATE_STORY,
                    String.valueOf(created.getStoryId()), actingAccountId);
            if (created.getSprintId() != null && created.getSprintId() > 0) {
                historyService.record(projectId, id, IssueType.STORY, HistoryType.APPEND_TO_SPRINT,
                        String.valueOf(created.getSprintId()), actingAccountId);
            }
            if (tagIds != null) {
                for (Long tagId : tagIds) {
                    if (tagId != null && tagId > 0) {
                        tagService.requireTag(projectId, tagId);
                        tagDao.addTagToStory(id, tagId, projectId);
                    }
                }
            }
            return getStory(projectId, id);
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to create story: " + e.getMessage(), e);
        }
    }

    @Transactional
    public StoryDto updateStory(long projectId, long storyId, String name, Integer status,
                                Integer estimate, Integer importance, Integer value,
                                String notes, String howToDemo, Long sprintId, boolean updateSprint,
                                long actingAccountId) {
        StoryObject existing = requireStory(projectId, storyId);
        if (name != null && !Objects.equals(existing.getName(), name.trim())) {
            existing.setName(name.trim());
            historyService.record(projectId, storyId, IssueType.STORY, HistoryType.NAME, existing.getName(), actingAccountId);
        }
        if (status != null && existing.getStatus() != status) {
            existing.setStatus(status);
            historyService.record(projectId, storyId, IssueType.STORY, HistoryType.STATUS,
                    status == StoryObject.STATUS_DONE ? "closed" : "new", actingAccountId);
        }
        if (estimate != null && existing.getEstimate() != estimate) {
            existing.setEstimate(estimate);
            historyService.record(projectId, storyId, IssueType.STORY, HistoryType.ESTIMATION,
                    String.valueOf(estimate), actingAccountId);
        }
        if (importance != null && existing.getImportance() != importance) {
            existing.setImportance(importance);
            historyService.record(projectId, storyId, IssueType.STORY, HistoryType.IMPORTANCE,
                    String.valueOf(importance), actingAccountId);
        }
        if (value != null && existing.getValue() != value) {
            existing.setValue(value);
            historyService.record(projectId, storyId, IssueType.STORY, HistoryType.VALUE,
                    String.valueOf(value), actingAccountId);
        }
        if (notes != null && !Objects.equals(existing.getNotes(), notes)) {
            existing.setNotes(notes);
            historyService.record(projectId, storyId, IssueType.STORY, HistoryType.NOTE, notes, actingAccountId);
        }
        if (howToDemo != null && !Objects.equals(existing.getHowToDemo(), howToDemo)) {
            existing.setHowToDemo(howToDemo);
            historyService.record(projectId, storyId, IssueType.STORY, HistoryType.HOWTODEMO, howToDemo, actingAccountId);
        }
        if (updateSprint) {
            Long normalized = (sprintId != null && sprintId > 0) ? sprintId : null;
            if (!Objects.equals(existing.getSprintId(), normalized)) {
                Long prev = existing.getSprintId();
                existing.setSprintId(normalized);
                if (prev != null && prev > 0) {
                    historyService.record(projectId, storyId, IssueType.STORY, HistoryType.REMOVE_FROM_SPRINT,
                            String.valueOf(prev), actingAccountId);
                }
                if (normalized != null) {
                    historyService.record(projectId, storyId, IssueType.STORY, HistoryType.APPEND_TO_SPRINT,
                            String.valueOf(normalized), actingAccountId);
                }
            }
        }
        storyDao.update(existing);
        return getStory(projectId, storyId);
    }

    @Transactional
    public void deleteStory(long projectId, long storyId) {
        requireStory(projectId, storyId);
        historyService.deleteByIssue(storyId, IssueType.STORY);
        storyDao.delete(storyId);
    }

    @Transactional
    public StoryDto addTag(long projectId, long storyId, long tagId) {
        requireStory(projectId, storyId);
        tagService.requireTag(projectId, tagId);
        try {
            boolean alreadyTagged = tagDao.getTagsOfStory(storyId).stream()
                    .anyMatch(t -> t.getObjectId() == tagId);
            if (!alreadyTagged) {
                tagDao.addTagToStory(storyId, tagId, projectId);
            }
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to attach tag: " + e.getMessage(), e);
        }
        return getStory(projectId, storyId);
    }

    @Transactional
    public StoryDto removeTag(long projectId, long storyId, long tagId) {
        requireStory(projectId, storyId);
        tagDao.removeTagFromStory(storyId, tagId);
        return getStory(projectId, storyId);
    }

    public StoryObject requireStory(long projectId, long storyId) {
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

    private StoryDto toDto(StoryObject s, List<TagObject> tags, List<AttachFileObject> files) {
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
