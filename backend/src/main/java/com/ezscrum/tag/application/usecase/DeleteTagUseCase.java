package com.ezscrum.tag.application.usecase;

import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface DeleteTagUseCase extends Usecase<DeleteTagUseCase.Input, VoidOutput, UsecaseException> {
    record Input(long projectId, long tagId) implements com.ezscrum.shared.application.usecase.Input {}
}