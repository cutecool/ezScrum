package com.ezscrum.story.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.attachfile.adapter.out.persistence.AttachFileGateway;
import com.ezscrum.history.adapter.out.persistence.HistoryGateway;
import com.ezscrum.history.application.support.HistorySupport;
import com.ezscrum.history.domain.enums.HistoryType;
import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.enums.IssueType;
import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.story.adapter.out.persistence.StoryGateway;
import com.ezscrum.story.application.dto.StoryDto;
import com.ezscrum.story.application.support.StorySupport;
import com.ezscrum.story.domain.model.StoryObject;
import com.ezscrum.tag.adapter.out.persistence.TagGateway;
import com.ezscrum.tag.application.support.TagSupport;

public class CreateStoryUseCaseImpl implements CreateStoryUseCase {

    private final StoryGateway storyGateway;
    private final TagGateway tagGateway;
    private final AttachFileGateway attachFileGateway;
    private final ProjectGateway projectGateway;
    private final HistoryGateway historyGateway;

    public CreateStoryUseCaseImpl(StoryGateway storyGateway, TagGateway tagGateway, AttachFileGateway attachFileGateway,
                                  ProjectGateway projectGateway, HistoryGateway historyGateway) {
        this.storyGateway = storyGateway;
        this.tagGateway = tagGateway;
        this.attachFileGateway = attachFileGateway;
        this.projectGateway = projectGateway;
        this.historyGateway = historyGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<StoryDto> output) throws UsecaseException {
        ProjectSupport.requireProject(projectGateway, input.projectId());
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
            long id = storyGateway.create(story);
            StoryObject created = StorySupport.requireStory(storyGateway, input.projectId(), id);
            HistorySupport.record(historyGateway, input.projectId(), id, IssueType.STORY, HistoryType.CREATE_STORY,
                    String.valueOf(created.getStoryId()), input.actingAccountId());
            if (created.getSprintId() != null && created.getSprintId() > 0) {
                HistorySupport.record(historyGateway, input.projectId(), id, IssueType.STORY, HistoryType.APPEND_TO_SPRINT,
                        String.valueOf(created.getSprintId()), input.actingAccountId());
            }
            if (input.tagIds() != null) {
                for (Long tagId : input.tagIds()) {
                    if (tagId != null && tagId > 0) {
                        TagSupport.requireTag(tagGateway, input.projectId(), tagId);
                        tagGateway.addTagToStory(id, tagId, input.projectId());
                    }
                }
            }
            output.setResult(StorySupport.loadStoryDto(storyGateway, tagGateway, attachFileGateway, input.projectId(), id));
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to create story: " + e.getMessage(), e);
        }
    }
}