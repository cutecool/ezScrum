package com.ezscrum.story.application.usecase;

import java.util.Objects;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.attachfile.adapter.out.persistence.AttachFileGateway;
import com.ezscrum.history.adapter.out.persistence.HistoryGateway;
import com.ezscrum.history.application.support.HistorySupport;
import com.ezscrum.history.domain.enums.HistoryType;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.enums.IssueType;
import com.ezscrum.story.adapter.out.persistence.StoryGateway;
import com.ezscrum.story.application.dto.StoryDto;
import com.ezscrum.story.application.support.StorySupport;
import com.ezscrum.story.domain.model.StoryObject;
import com.ezscrum.tag.adapter.out.persistence.TagGateway;

public class UpdateStoryUseCaseImpl implements UpdateStoryUseCase {

    private final StoryGateway storyGateway;
    private final TagGateway tagGateway;
    private final AttachFileGateway attachFileGateway;
    private final HistoryGateway historyGateway;

    public UpdateStoryUseCaseImpl(StoryGateway storyGateway, TagGateway tagGateway,
                                  AttachFileGateway attachFileGateway, HistoryGateway historyGateway) {
        this.storyGateway = storyGateway;
        this.tagGateway = tagGateway;
        this.attachFileGateway = attachFileGateway;
        this.historyGateway = historyGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<StoryDto> output) throws UsecaseException {
        long projectId = input.projectId();
        long storyId = input.storyId();
        long actingAccountId = input.actingAccountId();
        StoryObject existing = StorySupport.requireStory(storyGateway, projectId, storyId);
        if (input.name() != null && !Objects.equals(existing.getName(), input.name().trim())) {
            existing.setName(input.name().trim());
            HistorySupport.record(historyGateway, projectId, storyId, IssueType.STORY, HistoryType.NAME, existing.getName(), actingAccountId);
        }
        if (input.status() != null && existing.getStatus() != input.status()) {
            existing.setStatus(input.status());
            HistorySupport.record(historyGateway, projectId, storyId, IssueType.STORY, HistoryType.STATUS,
                    input.status() == StoryObject.STATUS_DONE ? "closed" : "new", actingAccountId);
        }
        if (input.estimate() != null && existing.getEstimate() != input.estimate()) {
            existing.setEstimate(input.estimate());
            HistorySupport.record(historyGateway, projectId, storyId, IssueType.STORY, HistoryType.ESTIMATION,
                    String.valueOf(input.estimate()), actingAccountId);
        }
        if (input.importance() != null && existing.getImportance() != input.importance()) {
            existing.setImportance(input.importance());
            HistorySupport.record(historyGateway, projectId, storyId, IssueType.STORY, HistoryType.IMPORTANCE,
                    String.valueOf(input.importance()), actingAccountId);
        }
        if (input.value() != null && existing.getValue() != input.value()) {
            existing.setValue(input.value());
            HistorySupport.record(historyGateway, projectId, storyId, IssueType.STORY, HistoryType.VALUE,
                    String.valueOf(input.value()), actingAccountId);
        }
        if (input.notes() != null && !Objects.equals(existing.getNotes(), input.notes())) {
            existing.setNotes(input.notes());
            HistorySupport.record(historyGateway, projectId, storyId, IssueType.STORY, HistoryType.NOTE, input.notes(), actingAccountId);
        }
        if (input.howToDemo() != null && !Objects.equals(existing.getHowToDemo(), input.howToDemo())) {
            existing.setHowToDemo(input.howToDemo());
            HistorySupport.record(historyGateway, projectId, storyId, IssueType.STORY, HistoryType.HOWTODEMO, input.howToDemo(), actingAccountId);
        }
        if (input.updateSprint()) {
            Long normalized = (input.sprintId() != null && input.sprintId() > 0) ? input.sprintId() : null;
            if (!Objects.equals(existing.getSprintId(), normalized)) {
                Long prev = existing.getSprintId();
                existing.setSprintId(normalized);
                if (prev != null && prev > 0) {
                    HistorySupport.record(historyGateway, projectId, storyId, IssueType.STORY, HistoryType.REMOVE_FROM_SPRINT,
                            String.valueOf(prev), actingAccountId);
                }
                if (normalized != null) {
                    HistorySupport.record(historyGateway, projectId, storyId, IssueType.STORY, HistoryType.APPEND_TO_SPRINT,
                            String.valueOf(normalized), actingAccountId);
                }
            }
        }
        storyGateway.update(existing);
        output.setResult(StorySupport.loadStoryDto(storyGateway, tagGateway, attachFileGateway, projectId, storyId));
    }
}