package com.ezscrum.task.application.usecase;


import java.util.List;
import com.ezscrum.task.application.service.TaskService.TaskDto;
import com.ezscrum.task.application.service.TaskService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class ListTasksUseCaseImpl implements ListTasksUseCase {

    private final TaskService taskService;

    public ListTasksUseCaseImpl(TaskService taskService) {
        this.taskService = taskService;
    }

    @Override
    public void execute(Input input, ResultOutput<List<TaskDto>> output) throws UsecaseException {
        output.setResult(taskService.listTasks(input.projectId(), input.storyId(), input.unassignedOnly()));
    }
}