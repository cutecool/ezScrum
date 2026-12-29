package com.ezscrum.story.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.attachfile.adapter.out.persistence.AttachFileDao;
import com.ezscrum.history.adapter.out.persistence.HistoryDao;
import com.ezscrum.history.application.support.HistorySupport;
import com.ezscrum.history.domain.enums.HistoryType;
import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.enums.IssueType;
import com.ezscrum.shared.domain.exception.DaoCheckException;
import com.ezscrum.story.adapter.out.persistence.StoryDao;
import com.ezscrum.story.application.dto.StoryDto;
import com.ezscrum.story.application.support.StorySupport;
import com.ezscrum.story.domain.model.StoryObject;
import com.ezscrum.tag.adapter.out.persistence.TagDao;
import com.ezscrum.tag.application.support.TagSupport;

public class CreateStoryUseCaseImpl implements CreateStoryUseCase {

    private final StoryDao storyDao;
    private final TagDao tagDao;
    private final AttachFileDao attachFileDao;
    private final ProjectDao projectDao;
    private final HistoryDao historyDao;

    public CreateStoryUseCaseImpl(StoryDao storyDao, TagDao tagDao, AttachFileDao attachFileDao,
                                  ProjectDao projectDao, HistoryDao historyDao) {
        this.storyDao = storyDao;
        this.tagDao = tagDao;
        this.attachFileDao = attachFileDao;
        this.projectDao = projectDao;
        this.historyDao = historyDao;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<StoryDto> output) throws UsecaseException {
        ProjectSupport.requireProject(projectDao, input.projectId());
        StoryObject story = new StoryObject()
                .setProjectId(input.projectId())
                .setName(input.name().trim())
                .setStatus(StoryObject.STATUS_UNCHECK)
                .setEstimate(input.estimate() != null ? input.estimate() : 0)
                .setImportance(input.importance() != null ? input.importance() : 0)
                .setValue(input.value() != null ? input.value() : 0)
                .setNotes(input.notes() != null ? input.notes() : "")
                .setHowToDemo(input.howToDemo() != null ? input.howToDemo() : "")
                .setSprintId(input.sprintId() != null && input.sprintId() > 0 ? input.sprintId() : null);
        try {
            long id = storyDao.create(story);
            StoryObject created = StorySupport.requireStory(storyDao, input.projectId(), id);
            HistorySupport.record(historyDao, input.projectId(), id, IssueType.STORY, HistoryType.CREATE_STORY,
                    String.valueOf(created.getStoryId()), input.actingAccountId());
            if (created.getSprintId() != null && created.getSprintId() > 0) {
                HistorySupport.record(historyDao, input.projectId(), id, IssueType.STORY, HistoryType.APPEND_TO_SPRINT,
                        String.valueOf(created.getSprintId()), input.actingAccountId());
            }
            if (input.tagIds() != null) {
                for (Long tagId : input.tagIds()) {
                    if (tagId != null && tagId > 0) {
                        TagSupport.requireTag(tagDao, input.projectId(), tagId);
                        tagDao.addTagToStory(id, tagId, input.projectId());
                    }
                }
            }
            output.setResult(StorySupport.loadStoryDto(storyDao, tagDao, attachFileDao, input.projectId(), id));
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to create story: " + e.getMessage(), e);
        }
    }
}