package com.ezscrum.release.application.usecase;

import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface DeleteReleaseUseCase extends Usecase<DeleteReleaseUseCase.Input, VoidOutput, UsecaseException> {
    record Input(long projectId, long releaseId) implements com.ezscrum.shared.application.usecase.Input {}
}