package com.ezscrum.unplanned.application.usecase;

import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface DeleteUnplannedUseCase extends Usecase<DeleteUnplannedUseCase.Input, VoidOutput, UsecaseException> {
    record Input(long projectId, long unplannedId) implements com.ezscrum.shared.application.usecase.Input {}
}