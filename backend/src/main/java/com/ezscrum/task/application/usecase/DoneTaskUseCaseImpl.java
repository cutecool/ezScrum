package com.ezscrum.task.application.usecase;

import org.springframework.stereotype.Service;

import com.ezscrum.task.application.service.TaskService.TaskDto;
import com.ezscrum.task.application.service.TaskService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class DoneTaskUseCaseImpl implements DoneTaskUseCase {

    private final TaskService taskService;

    public DoneTaskUseCaseImpl(TaskService taskService) {
        this.taskService = taskService;
    }

    @Override
    public void execute(Input input, ResultOutput<TaskDto> output) throws UsecaseException {
        output.setResult(taskService.doneTask(input.projectId(), input.taskId(), input.actual(), input.notes(), input.actingAccountId()));
    }
}