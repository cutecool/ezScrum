package com.ezscrum.attachfile.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.attachfile.adapter.out.persistence.AttachFileGateway;
import com.ezscrum.attachfile.application.support.AttachFileSupport;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;

public class DeleteAttachFileUseCaseImpl implements DeleteAttachFileUseCase {

    private final AttachFileGateway attachFileGateway;

    public DeleteAttachFileUseCaseImpl(AttachFileGateway attachFileGateway) {
        this.attachFileGateway = attachFileGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        AttachFileSupport.requireAttachFile(attachFileGateway, input.projectId(), input.attachFileId());
        attachFileGateway.delete(input.attachFileId());
    }
}