package com.ezscrum.history.application.usecase;

import java.util.List;

import org.springframework.stereotype.Service;

import com.ezscrum.history.application.service.HistoryService;
import com.ezscrum.history.application.service.HistoryService.HistoryDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.enums.IssueType;
import com.ezscrum.story.application.service.StoryService;
import com.ezscrum.task.application.service.TaskService;

@Service
public class GetIssueHistoriesUseCaseImpl implements GetIssueHistoriesUseCase {

    private final HistoryService historyService;
    private final StoryService storyService;
    private final TaskService taskService;

    public GetIssueHistoriesUseCaseImpl(HistoryService historyService,
                                        StoryService storyService,
                                        TaskService taskService) {
        this.historyService = historyService;
        this.storyService = storyService;
        this.taskService = taskService;
    }

    @Override
    public void execute(Input input, ResultOutput<List<HistoryDto>> output) throws UsecaseException {
        if (input.issueType() == IssueType.STORY) {
            storyService.requireStory(input.projectId(), input.issueId());
        } else if (input.issueType() == IssueType.TASK) {
            taskService.requireTask(input.projectId(), input.issueId());
        }
        output.setResult(historyService.getHistories(input.issueId(), input.issueType()));
    }
}