package com.ezscrum.task.application.usecase;

import org.springframework.stereotype.Service;

import com.ezscrum.task.application.service.TaskService;
import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class DeleteTaskUseCaseImpl implements DeleteTaskUseCase {

    private final TaskService taskService;

    public DeleteTaskUseCaseImpl(TaskService taskService) {
        this.taskService = taskService;
    }

    @Override
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        taskService.deleteTask(input.projectId(), input.taskId());
    }
}