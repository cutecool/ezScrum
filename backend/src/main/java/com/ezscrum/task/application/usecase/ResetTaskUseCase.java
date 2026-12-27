package com.ezscrum.task.application.usecase;

import com.ezscrum.task.application.service.TaskService.TaskDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface ResetTaskUseCase extends Usecase<ResetTaskUseCase.Input, ResultOutput<TaskDto>, UsecaseException> {
    record Input(long projectId, long taskId, String notes, long actingAccountId) implements com.ezscrum.shared.application.usecase.Input {}
}