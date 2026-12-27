package com.ezscrum.task.application.usecase;

import java.util.List;
import com.ezscrum.task.application.service.TaskService.TaskDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface ListTasksUseCase extends Usecase<ListTasksUseCase.Input, ResultOutput<List<TaskDto>>, UsecaseException> {
    record Input(long projectId, Long storyId, Boolean unassignedOnly) implements com.ezscrum.shared.application.usecase.Input {}
}