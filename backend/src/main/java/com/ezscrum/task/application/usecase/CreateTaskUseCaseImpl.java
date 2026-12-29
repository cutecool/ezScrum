package com.ezscrum.task.application.usecase;

import java.util.HashMap;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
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
import com.ezscrum.story.application.support.StorySupport;
import com.ezscrum.task.adapter.out.persistence.TaskGateway;
import com.ezscrum.task.application.dto.TaskDto;
import com.ezscrum.task.application.support.TaskSupport;
import com.ezscrum.task.domain.enums.TaskStatus;
import com.ezscrum.task.domain.model.TaskObject;

public class CreateTaskUseCaseImpl implements CreateTaskUseCase {

    private final TaskGateway taskGateway;
    private final AccountGateway accountGateway;
    private final HistoryGateway historyGateway;
    private final ProjectGateway projectGateway;
    private final StoryGateway storyGateway;

    public CreateTaskUseCaseImpl(TaskGateway taskGateway, AccountGateway accountGateway, HistoryGateway historyGateway,
                                 ProjectGateway projectGateway, StoryGateway storyGateway) {
        this.taskGateway = taskGateway;
        this.accountGateway = accountGateway;
        this.historyGateway = historyGateway;
        this.projectGateway = projectGateway;
        this.storyGateway = storyGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<TaskDto> output) throws UsecaseException {
        ProjectSupport.requireProject(projectGateway, input.projectId());
        if (input.storyId() != null && input.storyId() > 0) {
            StorySupport.requireStory(storyGateway, input.projectId(), input.storyId());
        }
        double est = input.estimate() != null ? input.estimate() : 0.0;
        TaskObject task = new TaskObject(input.projectId())
                .setName(input.name().trim())
                .setEstimate(est)
                .setRemains(est)
                .setActual(0.0)
                .setNotes(input.notes() != null ? input.notes() : "")
                .setHandlerId(input.handlerId() != null && input.handlerId() > 0 ? input.handlerId() : 0L)
                .setStatus(TaskStatus.UNCHECK)
                .setStoryId(input.storyId() != null && input.storyId() > 0 ? input.storyId() : null);
        try {
            long id = taskGateway.create(task);
            TaskObject created = TaskSupport.requireTask(taskGateway, input.projectId(), id);
            HistorySupport.record(historyGateway, input.projectId(), id, IssueType.TASK, HistoryType.CREATE_TASK,
                    String.valueOf(created.getTaskId()), input.actingAccountId());
            if (created.getStoryId() != null && created.getStoryId() > 0) {
                HistorySupport.record(historyGateway, input.projectId(), id, IssueType.TASK, HistoryType.APPEND_TO_STORY,
                        String.valueOf(created.getStoryId()), input.actingAccountId());
            }
            if (est > 0) {
                HistorySupport.record(historyGateway, input.projectId(), id, IssueType.TASK, HistoryType.ESTIMATION,
                        HistorySupport.formatNumber(String.valueOf(est)), input.actingAccountId());
                HistorySupport.record(historyGateway, input.projectId(), id, IssueType.TASK, HistoryType.REMAINS,
                        HistorySupport.formatNumber(String.valueOf(est)), input.actingAccountId());
            }
            if (input.partnerIds() != null) {
                for (Long pid : input.partnerIds()) {
                    if (pid != null && pid > 0) {
                        taskGateway.addPartner(id, pid, input.projectId());
                    }
                }
            }
            TaskObject reloaded = TaskSupport.requireTask(taskGateway, input.projectId(), id);
            output.setResult(TaskSupport.toDto(taskGateway, accountGateway, historyGateway, reloaded, new HashMap<>()));
        } catch (GatewayCheckException e) {
            throw new IllegalStateException("Failed to create task: " + e.getMessage(), e);
        }
    }
}