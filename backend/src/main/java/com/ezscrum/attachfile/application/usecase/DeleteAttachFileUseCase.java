package com.ezscrum.attachfile.application.usecase;

import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface DeleteAttachFileUseCase extends Usecase<DeleteAttachFileUseCase.Input, VoidOutput, UsecaseException> {
    record Input(long projectId, long attachFileId) implements com.ezscrum.shared.application.usecase.Input {}
}