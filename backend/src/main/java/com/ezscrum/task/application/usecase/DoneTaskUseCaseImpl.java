package com.ezscrum.task.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.task.application.dto.TaskDto;
import com.ezscrum.task.domain.enums.TaskStatus;

public class DoneTaskUseCaseImpl implements DoneTaskUseCase {

    private final UpdateTaskUseCase updateTaskUseCase;

    public DoneTaskUseCaseImpl(UpdateTaskUseCase updateTaskUseCase) {
        this.updateTaskUseCase = updateTaskUseCase;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<TaskDto> output) throws UsecaseException {
        updateTaskUseCase.execute(new UpdateTaskUseCase.Input(
                input.projectId(), input.taskId(), null, null, null, 0.0, input.actual(),
                TaskStatus.DONE, input.notes(), null, false, null, input.actingAccountId()), output);
    }
}