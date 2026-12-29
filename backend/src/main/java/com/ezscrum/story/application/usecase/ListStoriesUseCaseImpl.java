package com.ezscrum.story.application.usecase;

import java.util.List;
import java.util.Map;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.attachfile.adapter.out.persistence.AttachFileDao;
import com.ezscrum.attachfile.domain.model.AttachFileObject;
import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.DaoCheckException;
import com.ezscrum.story.adapter.out.persistence.StoryDao;
import com.ezscrum.story.application.dto.StoryDto;
import com.ezscrum.story.application.support.StorySupport;
import com.ezscrum.story.domain.model.StoryObject;
import com.ezscrum.tag.adapter.out.persistence.TagDao;
import com.ezscrum.tag.domain.model.TagObject;

public class ListStoriesUseCaseImpl implements ListStoriesUseCase {

    private final StoryDao storyDao;
    private final TagDao tagDao;
    private final AttachFileDao attachFileDao;
    private final ProjectDao projectDao;

    public ListStoriesUseCaseImpl(StoryDao storyDao, TagDao tagDao,
                                  AttachFileDao attachFileDao, ProjectDao projectDao) {
        this.storyDao = storyDao;
        this.tagDao = tagDao;
        this.attachFileDao = attachFileDao;
        this.projectDao = projectDao;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<List<StoryDto>> output) throws UsecaseException {
        ProjectSupport.requireProject(projectDao, input.projectId());
        try {
            List<StoryObject> stories;
            if (Boolean.TRUE.equals(input.unassignedOnly())) {
                stories = storyDao.getStoriesWithoutSprint(input.projectId());
            } else if (input.sprintId() != null && input.sprintId() > 0) {
                stories = storyDao.getStoriesBySprintId(input.sprintId()).stream()
                        .filter(s -> s.getProjectId() == input.projectId())
                        .toList();
            } else {
                stories = storyDao.getStoriesByProjectId(input.projectId());
            }
            Map<Long, List<TagObject>> tagsByStory = tagDao.getTagsGroupedByStoryId(input.projectId());
            Map<Long, List<AttachFileObject>> filesByStory = attachFileDao.getStoryAttachFilesGroupedByStoryId(input.projectId());
            output.setResult(stories.stream()
                    .map(s -> StorySupport.toDto(
                            s,
                            tagsByStory.getOrDefault(s.getId(), List.of()),
                            filesByStory.getOrDefault(s.getId(), List.of())))
                    .toList());
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to list stories: " + e.getMessage(), e);
        }
    }
}