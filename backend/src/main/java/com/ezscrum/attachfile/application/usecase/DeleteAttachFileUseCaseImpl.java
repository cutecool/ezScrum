package com.ezscrum.attachfile.application.usecase;

import org.springframework.stereotype.Service;

import com.ezscrum.attachfile.application.service.AttachFileService;
import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class DeleteAttachFileUseCaseImpl implements DeleteAttachFileUseCase {

    private final AttachFileService attachFileService;

    public DeleteAttachFileUseCaseImpl(AttachFileService attachFileService) {
        this.attachFileService = attachFileService;
    }

    @Override
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        attachFileService.delete(input.projectId(), input.attachFileId());
    }
}