package com.ezscrum.task.application.usecase;

import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface DeleteTaskUseCase extends Usecase<DeleteTaskUseCase.Input, VoidOutput, UsecaseException> {
    record Input(long projectId, long taskId) implements com.ezscrum.shared.application.usecase.Input {}
}