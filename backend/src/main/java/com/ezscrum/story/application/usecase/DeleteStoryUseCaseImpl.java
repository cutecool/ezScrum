package com.ezscrum.story.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.history.adapter.out.persistence.HistoryDao;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.shared.domain.enums.IssueType;
import com.ezscrum.story.adapter.out.persistence.StoryDao;
import com.ezscrum.story.application.support.StorySupport;

public class DeleteStoryUseCaseImpl implements DeleteStoryUseCase {

    private final StoryDao storyDao;
    private final HistoryDao historyDao;

    public DeleteStoryUseCaseImpl(StoryDao storyDao, HistoryDao historyDao) {
        this.storyDao = storyDao;
        this.historyDao = historyDao;
    }

    @Override
    @Transactional
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        StorySupport.requireStory(storyDao, input.projectId(), input.storyId());
        historyDao.deleteByIssue(input.storyId(), IssueType.STORY);
        storyDao.delete(input.storyId());
    }
}