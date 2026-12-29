package com.ezscrum.task.application.usecase;

import com.ezscrum.task.application.dto.TaskDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface ReopenTaskUseCase extends Usecase<ReopenTaskUseCase.Input, ResultOutput<TaskDto>, UsecaseException> {
    record Input(long projectId, long taskId, Double remains, String notes, long actingAccountId) implements com.ezscrum.shared.application.usecase.Input {}
}