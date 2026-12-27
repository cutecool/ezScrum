package com.ezscrum.task.application.usecase;

import org.springframework.stereotype.Service;

import java.util.List;
import com.ezscrum.task.application.service.TaskService.TaskDto;
import com.ezscrum.task.application.service.TaskService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class CheckOutTaskUseCaseImpl implements CheckOutTaskUseCase {

    private final TaskService taskService;

    public CheckOutTaskUseCaseImpl(TaskService taskService) {
        this.taskService = taskService;
    }

    @Override
    public void execute(Input input, ResultOutput<TaskDto> output) throws UsecaseException {
        output.setResult(taskService.checkOutTask(input.projectId(), input.taskId(), input.handlerId(), input.partnerIds(), input.notes(), input.actingAccountId()));
    }
}