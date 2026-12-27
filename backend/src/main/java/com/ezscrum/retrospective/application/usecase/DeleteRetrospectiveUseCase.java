package com.ezscrum.retrospective.application.usecase;

import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface DeleteRetrospectiveUseCase extends Usecase<DeleteRetrospectiveUseCase.Input, VoidOutput, UsecaseException> {
    record Input(long projectId, long retroId) implements com.ezscrum.shared.application.usecase.Input {}
}