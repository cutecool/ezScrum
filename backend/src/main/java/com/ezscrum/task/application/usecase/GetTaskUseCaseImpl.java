package com.ezscrum.task.application.usecase;

import java.util.HashMap;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.history.adapter.out.persistence.HistoryGateway;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.task.adapter.out.persistence.TaskGateway;
import com.ezscrum.task.application.dto.TaskDto;
import com.ezscrum.task.application.support.TaskSupport;
import com.ezscrum.task.domain.model.TaskObject;

public class GetTaskUseCaseImpl implements GetTaskUseCase {

    private final TaskGateway taskGateway;
    private final AccountGateway accountGateway;
    private final HistoryGateway historyGateway;

    public GetTaskUseCaseImpl(TaskGateway taskGateway, AccountGateway accountGateway, HistoryGateway historyGateway) {
        this.taskGateway = taskGateway;
        this.accountGateway = accountGateway;
        this.historyGateway = historyGateway;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<TaskDto> output) throws UsecaseException {
        TaskObject task = TaskSupport.requireTask(taskGateway, input.projectId(), input.taskId());
        output.setResult(TaskSupport.toDto(taskGateway, accountGateway, historyGateway, task, new HashMap<>()));
    }
}