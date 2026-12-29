package com.ezscrum.task.application.usecase;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.task.application.dto.TaskDto;
import com.ezscrum.task.domain.enums.TaskStatus;

public class ResetTaskUseCaseImpl implements ResetTaskUseCase {

    private final UpdateTaskUseCase updateTaskUseCase;

    public ResetTaskUseCaseImpl(UpdateTaskUseCase updateTaskUseCase) {
        this.updateTaskUseCase = updateTaskUseCase;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<TaskDto> output) throws UsecaseException {
        updateTaskUseCase.execute(new UpdateTaskUseCase.Input(
                input.projectId(), input.taskId(), null, 0L, null, null, null,
                TaskStatus.UNCHECK, input.notes(), null, false, List.of(), input.actingAccountId()), output);
    }
}