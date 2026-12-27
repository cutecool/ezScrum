package com.ezscrum.tag.application.service;

import com.ezscrum.project.application.service.ProjectService;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.tag.adapter.out.persistence.TagDao;
import com.ezscrum.shared.domain.exception.DaoCheckException;
import com.ezscrum.tag.domain.model.TagObject;
import com.ezscrum.shared.domain.exception.ConflictException;
import com.ezscrum.shared.domain.exception.ResourceNotFoundException;

@Service
public class TagService {

    private final TagDao tagDao;
    private final ProjectService projectService;

    public TagService(TagDao tagDao, ProjectService projectService) {
        this.tagDao = tagDao;
        this.projectService = projectService;
    }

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

    @Transactional(readOnly = true)
    public List<TagDto> listTags(long projectId) {
        projectService.requireProject(projectId);
        try {
            return tagDao.getTagsOfProject(projectId).stream().map(TagDto::from).toList();
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to list tags: " + e.getMessage(), e);
        }
    }

    @Transactional
    public TagDto createTag(long projectId, String name) {
        projectService.requireProject(projectId);
        String trimmed = name.trim();
        try {
            if (tagDao.getTagByNameInSpecificProject(projectId, trimmed) != null) {
                throw new ConflictException("Tag already exists in project: " + trimmed);
            }
            TagObject tag = new TagObject().setProjectId(projectId).setName(trimmed);
            long id = tagDao.create(tag);
            return TagDto.from(requireTag(projectId, id));
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to create tag: " + e.getMessage(), e);
        }
    }

    @Transactional
    public TagDto updateTag(long projectId, long tagId, String name) {
        TagObject existing = requireTag(projectId, tagId);
        String trimmed = name.trim();
        try {
            TagObject conflict = tagDao.getTagByNameInSpecificProject(projectId, trimmed);
            if (conflict != null && conflict.getObjectId() != tagId) {
                throw new ConflictException("Tag name already exists in project: " + trimmed);
            }
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to validate tag name: " + e.getMessage(), e);
        }
        existing.setName(trimmed);
        tagDao.update(existing);
        return TagDto.from(requireTag(projectId, tagId));
    }

    @Transactional
    public void deleteTag(long projectId, long tagId) {
        requireTag(projectId, tagId);
        tagDao.delete(tagId);
    }

    public TagObject requireTag(long projectId, long tagId) {
        try {
            TagObject tag = tagDao.get(tagId);
            if (tag == null || tag.getProjectId() != projectId) {
                throw new ResourceNotFoundException("Tag not found: " + tagId);
            }
            return tag;
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to load tag: " + e.getMessage(), e);
        }
    }
}
