package com.ezscrum.task.application.usecase;

import java.util.HashMap;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountDao;
import com.ezscrum.history.adapter.out.persistence.HistoryDao;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.task.adapter.out.persistence.TaskDao;
import com.ezscrum.task.application.dto.TaskDto;
import com.ezscrum.task.application.support.TaskSupport;
import com.ezscrum.task.domain.model.TaskObject;

public class GetTaskUseCaseImpl implements GetTaskUseCase {

    private final TaskDao taskDao;
    private final AccountDao accountDao;
    private final HistoryDao historyDao;

    public GetTaskUseCaseImpl(TaskDao taskDao, AccountDao accountDao, HistoryDao historyDao) {
        this.taskDao = taskDao;
        this.accountDao = accountDao;
        this.historyDao = historyDao;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<TaskDto> output) throws UsecaseException {
        TaskObject task = TaskSupport.requireTask(taskDao, input.projectId(), input.taskId());
        output.setResult(TaskSupport.toDto(taskDao, accountDao, historyDao, task, new HashMap<>()));
    }
}