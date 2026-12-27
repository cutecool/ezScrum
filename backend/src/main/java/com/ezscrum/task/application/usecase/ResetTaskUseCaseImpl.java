package com.ezscrum.task.application.usecase;

import org.springframework.stereotype.Service;

import com.ezscrum.task.application.service.TaskService.TaskDto;
import com.ezscrum.task.application.service.TaskService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class ResetTaskUseCaseImpl implements ResetTaskUseCase {

    private final TaskService taskService;

    public ResetTaskUseCaseImpl(TaskService taskService) {
        this.taskService = taskService;
    }

    @Override
    public void execute(Input input, ResultOutput<TaskDto> output) throws UsecaseException {
        output.setResult(taskService.resetTask(input.projectId(), input.taskId(), input.notes(), input.actingAccountId()));
    }
}