package com.ezscrum.sprint.application.usecase;

import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface DeleteSprintUseCase extends Usecase<DeleteSprintUseCase.Input, VoidOutput, UsecaseException> {
    record Input(long projectId, long sprintId) implements com.ezscrum.shared.application.usecase.Input {}
}