package com.ezscrum.attachfile.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.attachfile.adapter.out.persistence.AttachFileDao;
import com.ezscrum.attachfile.application.support.AttachFileSupport;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;

public class DeleteAttachFileUseCaseImpl implements DeleteAttachFileUseCase {

    private final AttachFileDao attachFileDao;

    public DeleteAttachFileUseCaseImpl(AttachFileDao attachFileDao) {
        this.attachFileDao = attachFileDao;
    }

    @Override
    @Transactional
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        AttachFileSupport.requireAttachFile(attachFileDao, input.projectId(), input.attachFileId());
        attachFileDao.delete(input.attachFileId());
    }
}