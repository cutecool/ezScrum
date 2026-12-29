package com.ezscrum.task.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.history.adapter.out.persistence.HistoryGateway;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.shared.domain.enums.IssueType;
import com.ezscrum.task.adapter.out.persistence.TaskGateway;
import com.ezscrum.task.application.support.TaskSupport;

public class DeleteTaskUseCaseImpl implements DeleteTaskUseCase {

    private final TaskGateway taskGateway;
    private final HistoryGateway historyGateway;

    public DeleteTaskUseCaseImpl(TaskGateway taskGateway, HistoryGateway historyGateway) {
        this.taskGateway = taskGateway;
        this.historyGateway = historyGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        TaskSupport.requireTask(taskGateway, input.projectId(), input.taskId());
        historyGateway.deleteByIssue(input.taskId(), IssueType.TASK);
        taskGateway.delete(input.taskId());
    }
}