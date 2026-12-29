package com.ezscrum.task.application.usecase;

import java.util.HashMap;
import java.util.Objects;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountDao;
import com.ezscrum.history.adapter.out.persistence.HistoryDao;
import com.ezscrum.history.application.support.HistorySupport;
import com.ezscrum.history.domain.enums.HistoryType;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.enums.IssueType;
import com.ezscrum.story.adapter.out.persistence.StoryDao;
import com.ezscrum.story.application.support.StorySupport;
import com.ezscrum.task.adapter.out.persistence.TaskDao;
import com.ezscrum.task.application.dto.TaskDto;
import com.ezscrum.task.application.support.TaskSupport;
import com.ezscrum.task.domain.model.TaskObject;

public class UpdateTaskUseCaseImpl implements UpdateTaskUseCase {

    private final TaskDao taskDao;
    private final AccountDao accountDao;
    private final HistoryDao historyDao;
    private final StoryDao storyDao;

    public UpdateTaskUseCaseImpl(TaskDao taskDao, AccountDao accountDao, HistoryDao historyDao, StoryDao storyDao) {
        this.taskDao = taskDao;
        this.accountDao = accountDao;
        this.historyDao = historyDao;
        this.storyDao = storyDao;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<TaskDto> output) throws UsecaseException {
        long projectId = input.projectId();
        long taskId = input.taskId();
        long actingAccountId = input.actingAccountId();
        TaskObject existing = TaskSupport.requireTask(taskDao, projectId, taskId);
        if (input.name() != null && !Objects.equals(existing.getName(), input.name().trim())) {
            existing.setName(input.name().trim());
            HistorySupport.record(historyDao, projectId, taskId, IssueType.TASK, HistoryType.NAME, existing.getName(), actingAccountId);
        }
        if (input.handlerId() != null && existing.getHandlerId() != input.handlerId()) {
            existing.setHandlerId(Math.max(0L, input.handlerId()));
            HistorySupport.record(historyDao, projectId, taskId, IssueType.TASK, HistoryType.HANDLER,
                    String.valueOf(existing.getHandlerId()), actingAccountId);
        }
        if (input.estimate() != null && Double.compare(existing.getEstimate(), input.estimate()) != 0) {
            existing.setEstimate(input.estimate());
            HistorySupport.record(historyDao, projectId, taskId, IssueType.TASK, HistoryType.ESTIMATION,
                    HistorySupport.formatNumber(String.valueOf(input.estimate())), actingAccountId);
        }
        if (input.remains() != null && Double.compare(existing.getRemains(), input.remains()) != 0) {
            existing.setRemains(input.remains());
            HistorySupport.record(historyDao, projectId, taskId, IssueType.TASK, HistoryType.REMAINS,
                    HistorySupport.formatNumber(String.valueOf(input.remains())), actingAccountId);
        }
        if (input.actual() != null && Double.compare(existing.getActual(), input.actual()) != 0) {
            existing.setActual(input.actual());
            HistorySupport.record(historyDao, projectId, taskId, IssueType.TASK, HistoryType.ACTUAL,
                    HistorySupport.formatNumber(String.valueOf(input.actual())), actingAccountId);
        }
        if (input.status() != null && existing.getStatus() != input.status()) {
            existing.setStatus(input.status());
            HistorySupport.record(historyDao, projectId, taskId, IssueType.TASK, HistoryType.STATUS,
                    input.status().getName(), actingAccountId);
        }
        if (input.notes() != null && !Objects.equals(existing.getNotes(), input.notes())) {
            existing.setNotes(input.notes());
            HistorySupport.record(historyDao, projectId, taskId, IssueType.TASK, HistoryType.NOTE, input.notes(), actingAccountId);
        }
        if (input.updateStory()) {
            Long normalized = (input.storyId() != null && input.storyId() > 0) ? input.storyId() : null;
            if (normalized != null) {
                StorySupport.requireStory(storyDao, projectId, normalized);
            }
            if (!Objects.equals(existing.getStoryId(), normalized)) {
                Long prev = existing.getStoryId();
                existing.setStoryId(normalized);
                if (prev != null && prev > 0) {
                    HistorySupport.record(historyDao, projectId, taskId, IssueType.TASK, HistoryType.REMOVE_FROM_STORY,
                            String.valueOf(prev), actingAccountId);
                }
                if (normalized != null) {
                    HistorySupport.record(historyDao, projectId, taskId, IssueType.TASK, HistoryType.APPEND_TO_STORY,
                            String.valueOf(normalized), actingAccountId);
                }
            }
        }
        taskDao.update(existing);
        if (input.partnerIds() != null) {
            TaskSupport.replacePartners(taskDao, historyDao, projectId, taskId, input.partnerIds(), actingAccountId);
        }
        TaskObject reloaded = TaskSupport.requireTask(taskDao, projectId, taskId);
        output.setResult(TaskSupport.toDto(taskDao, accountDao, historyDao, reloaded, new HashMap<>()));
    }
}