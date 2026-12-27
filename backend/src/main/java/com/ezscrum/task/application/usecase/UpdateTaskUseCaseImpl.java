package com.ezscrum.task.application.usecase;

import org.springframework.stereotype.Service;

import java.util.List;
import com.ezscrum.task.application.service.TaskService.TaskDto;
import com.ezscrum.task.domain.enums.TaskStatus;
import com.ezscrum.task.application.service.TaskService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class UpdateTaskUseCaseImpl implements UpdateTaskUseCase {

    private final TaskService taskService;

    public UpdateTaskUseCaseImpl(TaskService taskService) {
        this.taskService = taskService;
    }

    @Override
    public void execute(Input input, ResultOutput<TaskDto> output) throws UsecaseException {
        output.setResult(taskService.updateTask(input.projectId(), input.taskId(), input.name(), input.handlerId(), input.estimate(), input.remains(), input.actual(), input.status(), input.notes(), input.storyId(), input.updateStory(), input.partnerIds(), input.actingAccountId()));
    }
}