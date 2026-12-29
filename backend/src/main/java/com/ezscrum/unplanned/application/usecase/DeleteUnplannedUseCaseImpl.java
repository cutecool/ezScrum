package com.ezscrum.unplanned.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.unplanned.adapter.out.persistence.UnplannedDao;
import com.ezscrum.unplanned.application.support.UnplannedSupport;

public class DeleteUnplannedUseCaseImpl implements DeleteUnplannedUseCase {

    private final UnplannedDao unplannedDao;

    public DeleteUnplannedUseCaseImpl(UnplannedDao unplannedDao) {
        this.unplannedDao = unplannedDao;
    }

    @Override
    @Transactional
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        UnplannedSupport.requireUnplanned(unplannedDao, input.projectId(), input.unplannedId());
        unplannedDao.delete(input.unplannedId());
    }
}