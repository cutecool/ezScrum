package com.ezscrum.task.application.usecase;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.history.adapter.out.persistence.HistoryGateway;
import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.story.adapter.out.persistence.StoryGateway;
import com.ezscrum.story.application.support.StorySupport;
import com.ezscrum.task.adapter.out.persistence.TaskGateway;
import com.ezscrum.task.application.dto.TaskDto;
import com.ezscrum.task.application.support.TaskSupport;
import com.ezscrum.task.domain.model.TaskObject;

public class ListTasksUseCaseImpl implements ListTasksUseCase {

    private final TaskGateway taskGateway;
    private final AccountGateway accountGateway;
    private final HistoryGateway historyGateway;
    private final ProjectGateway projectGateway;
    private final StoryGateway storyGateway;

    public ListTasksUseCaseImpl(TaskGateway taskGateway, AccountGateway accountGateway, HistoryGateway historyGateway,
                                ProjectGateway projectGateway, StoryGateway storyGateway) {
        this.taskGateway = taskGateway;
        this.accountGateway = accountGateway;
        this.historyGateway = historyGateway;
        this.projectGateway = projectGateway;
        this.storyGateway = storyGateway;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<List<TaskDto>> output) throws UsecaseException {
        ProjectSupport.requireProject(projectGateway, input.projectId());
        try {
            List<TaskObject> tasks;
            if (Boolean.TRUE.equals(input.unassignedOnly())) {
                tasks = taskGateway.getTasksWithoutStory(input.projectId());
            } else if (input.storyId() != null && input.storyId() > 0) {
                StorySupport.requireStory(storyGateway, input.projectId(), input.storyId());
                tasks = taskGateway.getTasksByStoryId(input.storyId());
            } else {
                tasks = taskGateway.getTasksWithoutStory(input.projectId());
            }
            Map<Long, AccountObject> accountCache = new HashMap<>();
            output.setResult(tasks.stream()
                    .map(t -> TaskSupport.toDto(taskGateway, accountGateway, historyGateway, t, accountCache))
                    .toList());
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to list tasks: " + e.getMessage(), e);
        }
    }
}