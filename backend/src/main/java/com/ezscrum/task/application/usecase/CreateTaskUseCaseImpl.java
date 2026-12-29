package com.ezscrum.task.application.usecase;

import java.util.HashMap;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountDao;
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
import com.ezscrum.story.application.support.StorySupport;
import com.ezscrum.task.adapter.out.persistence.TaskDao;
import com.ezscrum.task.application.dto.TaskDto;
import com.ezscrum.task.application.support.TaskSupport;
import com.ezscrum.task.domain.enums.TaskStatus;
import com.ezscrum.task.domain.model.TaskObject;

public class CreateTaskUseCaseImpl implements CreateTaskUseCase {

    private final TaskDao taskDao;
    private final AccountDao accountDao;
    private final HistoryDao historyDao;
    private final ProjectDao projectDao;
    private final StoryDao storyDao;

    public CreateTaskUseCaseImpl(TaskDao taskDao, AccountDao accountDao, HistoryDao historyDao,
                                 ProjectDao projectDao, StoryDao storyDao) {
        this.taskDao = taskDao;
        this.accountDao = accountDao;
        this.historyDao = historyDao;
        this.projectDao = projectDao;
        this.storyDao = storyDao;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<TaskDto> output) throws UsecaseException {
        ProjectSupport.requireProject(projectDao, input.projectId());
        if (input.storyId() != null && input.storyId() > 0) {
            StorySupport.requireStory(storyDao, input.projectId(), input.storyId());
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
            long id = taskDao.create(task);
            TaskObject created = TaskSupport.requireTask(taskDao, input.projectId(), id);
            HistorySupport.record(historyDao, input.projectId(), id, IssueType.TASK, HistoryType.CREATE_TASK,
                    String.valueOf(created.getTaskId()), input.actingAccountId());
            if (created.getStoryId() != null && created.getStoryId() > 0) {
                HistorySupport.record(historyDao, input.projectId(), id, IssueType.TASK, HistoryType.APPEND_TO_STORY,
                        String.valueOf(created.getStoryId()), input.actingAccountId());
            }
            if (est > 0) {
                HistorySupport.record(historyDao, input.projectId(), id, IssueType.TASK, HistoryType.ESTIMATION,
                        HistorySupport.formatNumber(String.valueOf(est)), input.actingAccountId());
                HistorySupport.record(historyDao, input.projectId(), id, IssueType.TASK, HistoryType.REMAINS,
                        HistorySupport.formatNumber(String.valueOf(est)), input.actingAccountId());
            }
            if (input.partnerIds() != null) {
                for (Long pid : input.partnerIds()) {
                    if (pid != null && pid > 0) {
                        taskDao.addPartner(id, pid, input.projectId());
                    }
                }
            }
            TaskObject reloaded = TaskSupport.requireTask(taskDao, input.projectId(), id);
            output.setResult(TaskSupport.toDto(taskDao, accountDao, historyDao, reloaded, new HashMap<>()));
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to create task: " + e.getMessage(), e);
        }
    }
}