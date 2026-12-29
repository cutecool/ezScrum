package com.ezscrum.task.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.history.adapter.out.persistence.HistoryDao;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.shared.domain.enums.IssueType;
import com.ezscrum.task.adapter.out.persistence.TaskDao;
import com.ezscrum.task.application.support.TaskSupport;

public class DeleteTaskUseCaseImpl implements DeleteTaskUseCase {

    private final TaskDao taskDao;
    private final HistoryDao historyDao;

    public DeleteTaskUseCaseImpl(TaskDao taskDao, HistoryDao historyDao) {
        this.taskDao = taskDao;
        this.historyDao = historyDao;
    }

    @Override
    @Transactional
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        TaskSupport.requireTask(taskDao, input.projectId(), input.taskId());
        historyDao.deleteByIssue(input.taskId(), IssueType.TASK);
        taskDao.delete(input.taskId());
    }
}