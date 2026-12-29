package com.ezscrum.task.application.usecase;

import java.util.HashMap;
import java.util.Objects;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.history.adapter.out.persistence.HistoryGateway;
import com.ezscrum.history.application.support.HistorySupport;
import com.ezscrum.history.domain.enums.HistoryType;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.enums.IssueType;
import com.ezscrum.story.adapter.out.persistence.StoryGateway;
import com.ezscrum.story.application.support.StorySupport;
import com.ezscrum.task.adapter.out.persistence.TaskGateway;
import com.ezscrum.task.application.dto.TaskDto;
import com.ezscrum.task.application.support.TaskSupport;
import com.ezscrum.task.domain.model.TaskObject;

public class UpdateTaskUseCaseImpl implements UpdateTaskUseCase {

    private final TaskGateway taskGateway;
    private final AccountGateway accountGateway;
    private final HistoryGateway historyGateway;
    private final StoryGateway storyGateway;

    public UpdateTaskUseCaseImpl(TaskGateway taskGateway, AccountGateway accountGateway, HistoryGateway historyGateway, StoryGateway storyGateway) {
        this.taskGateway = taskGateway;
        this.accountGateway = accountGateway;
        this.historyGateway = historyGateway;
        this.storyGateway = storyGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<TaskDto> output) throws UsecaseException {
        long projectId = input.projectId();
        long taskId = input.taskId();
        long actingAccountId = input.actingAccountId();
        TaskObject existing = TaskSupport.requireTask(taskGateway, projectId, taskId);
        if (input.name() != null && !Objects.equals(existing.getName(), input.name().trim())) {
            existing.setName(input.name().trim());
            HistorySupport.record(historyGateway, projectId, taskId, IssueType.TASK, HistoryType.NAME, existing.getName(), actingAccountId);
        }
        if (input.handlerId() != null && existing.getHandlerId() != input.handlerId()) {
            existing.setHandlerId(Math.max(0L, input.handlerId()));
            HistorySupport.record(historyGateway, projectId, taskId, IssueType.TASK, HistoryType.HANDLER,
                    String.valueOf(existing.getHandlerId()), actingAccountId);
        }
        if (input.estimate() != null && Double.compare(existing.getEstimate(), input.estimate()) != 0) {
            existing.setEstimate(input.estimate());
            HistorySupport.record(historyGateway, projectId, taskId, IssueType.TASK, HistoryType.ESTIMATION,
                    HistorySupport.formatNumber(String.valueOf(input.estimate())), actingAccountId);
        }
        if (input.remains() != null && Double.compare(existing.getRemains(), input.remains()) != 0) {
            existing.setRemains(input.remains());
            HistorySupport.record(historyGateway, projectId, taskId, IssueType.TASK, HistoryType.REMAINS,
                    HistorySupport.formatNumber(String.valueOf(input.remains())), actingAccountId);
        }
        if (input.actual() != null && Double.compare(existing.getActual(), input.actual()) != 0) {
            existing.setActual(input.actual());
            HistorySupport.record(historyGateway, projectId, taskId, IssueType.TASK, HistoryType.ACTUAL,
                    HistorySupport.formatNumber(String.valueOf(input.actual())), actingAccountId);
        }
        if (input.status() != null && existing.getStatus() != input.status()) {
            existing.setStatus(input.status());
            HistorySupport.record(historyGateway, projectId, taskId, IssueType.TASK, HistoryType.STATUS,
                    input.status().getName(), actingAccountId);
        }
        if (input.notes() != null && !Objects.equals(existing.getNotes(), input.notes())) {
            existing.setNotes(input.notes());
            HistorySupport.record(historyGateway, projectId, taskId, IssueType.TASK, HistoryType.NOTE, input.notes(), actingAccountId);
        }
        if (input.updateStory()) {
            Long normalized = (input.storyId() != null && input.storyId() > 0) ? input.storyId() : null;
            if (normalized != null) {
                StorySupport.requireStory(storyGateway, projectId, normalized);
            }
            if (!Objects.equals(existing.getStoryId(), normalized)) {
                Long prev = existing.getStoryId();
                existing.setStoryId(normalized);
                if (prev != null && prev > 0) {
                    HistorySupport.record(historyGateway, projectId, taskId, IssueType.TASK, HistoryType.REMOVE_FROM_STORY,
                            String.valueOf(prev), actingAccountId);
                }
                if (normalized != null) {
                    HistorySupport.record(historyGateway, projectId, taskId, IssueType.TASK, HistoryType.APPEND_TO_STORY,
                            String.valueOf(normalized), actingAccountId);
                }
            }
        }
        taskGateway.update(existing);
        if (input.partnerIds() != null) {
            TaskSupport.replacePartners(taskGateway, historyGateway, projectId, taskId, input.partnerIds(), actingAccountId);
        }
        TaskObject reloaded = TaskSupport.requireTask(taskGateway, projectId, taskId);
        output.setResult(TaskSupport.toDto(taskGateway, accountGateway, historyGateway, reloaded, new HashMap<>()));
    }
}