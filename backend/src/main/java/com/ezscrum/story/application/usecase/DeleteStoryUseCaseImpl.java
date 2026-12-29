package com.ezscrum.story.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.history.adapter.out.persistence.HistoryGateway;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.shared.domain.enums.IssueType;
import com.ezscrum.story.adapter.out.persistence.StoryGateway;
import com.ezscrum.story.application.support.StorySupport;

public class DeleteStoryUseCaseImpl implements DeleteStoryUseCase {

    private final StoryGateway storyGateway;
    private final HistoryGateway historyGateway;

    public DeleteStoryUseCaseImpl(StoryGateway storyGateway, HistoryGateway historyGateway) {
        this.storyGateway = storyGateway;
        this.historyGateway = historyGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        StorySupport.requireStory(storyGateway, input.projectId(), input.storyId());
        historyGateway.deleteByIssue(input.storyId(), IssueType.STORY);
        storyGateway.delete(input.storyId());
    }
}