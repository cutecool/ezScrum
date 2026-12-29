package com.ezscrum.task.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.task.application.dto.TaskDto;
import com.ezscrum.task.domain.enums.TaskStatus;

public class CheckOutTaskUseCaseImpl implements CheckOutTaskUseCase {

    private final UpdateTaskUseCase updateTaskUseCase;

    public CheckOutTaskUseCaseImpl(UpdateTaskUseCase updateTaskUseCase) {
        this.updateTaskUseCase = updateTaskUseCase;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<TaskDto> output) throws UsecaseException {
        updateTaskUseCase.execute(new UpdateTaskUseCase.Input(
                input.projectId(), input.taskId(), null, input.handlerId(), null, null, null,
                TaskStatus.CHECKOUT, input.notes(), null, false, input.partnerIds(), input.actingAccountId()), output);
    }
}