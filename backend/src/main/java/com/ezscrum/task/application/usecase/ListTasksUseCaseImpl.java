package com.ezscrum.task.application.usecase;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountDao;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.history.adapter.out.persistence.HistoryDao;
import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.DaoCheckException;
import com.ezscrum.story.adapter.out.persistence.StoryDao;
import com.ezscrum.story.application.support.StorySupport;
import com.ezscrum.task.adapter.out.persistence.TaskDao;
import com.ezscrum.task.application.dto.TaskDto;
import com.ezscrum.task.application.support.TaskSupport;
import com.ezscrum.task.domain.model.TaskObject;

public class ListTasksUseCaseImpl implements ListTasksUseCase {

    private final TaskDao taskDao;
    private final AccountDao accountDao;
    private final HistoryDao historyDao;
    private final ProjectDao projectDao;
    private final StoryDao storyDao;

    public ListTasksUseCaseImpl(TaskDao taskDao, AccountDao accountDao, HistoryDao historyDao,
                                ProjectDao projectDao, StoryDao storyDao) {
        this.taskDao = taskDao;
        this.accountDao = accountDao;
        this.historyDao = historyDao;
        this.projectDao = projectDao;
        this.storyDao = storyDao;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<List<TaskDto>> output) throws UsecaseException {
        ProjectSupport.requireProject(projectDao, input.projectId());
        try {
            List<TaskObject> tasks;
            if (Boolean.TRUE.equals(input.unassignedOnly())) {
                tasks = taskDao.getTasksWithoutStory(input.projectId());
            } else if (input.storyId() != null && input.storyId() > 0) {
                StorySupport.requireStory(storyDao, input.projectId(), input.storyId());
                tasks = taskDao.getTasksByStoryId(input.storyId());
            } else {
                tasks = taskDao.getTasksWithoutStory(input.projectId());
            }
            Map<Long, AccountObject> accountCache = new HashMap<>();
            output.setResult(tasks.stream()
                    .map(t -> TaskSupport.toDto(taskDao, accountDao, historyDao, t, accountCache))
                    .toList());
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to list tasks: " + e.getMessage(), e);
        }
    }
}