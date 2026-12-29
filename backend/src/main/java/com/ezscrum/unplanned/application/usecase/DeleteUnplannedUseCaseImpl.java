package com.ezscrum.unplanned.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.unplanned.adapter.out.persistence.UnplannedGateway;
import com.ezscrum.unplanned.application.support.UnplannedSupport;

public class DeleteUnplannedUseCaseImpl implements DeleteUnplannedUseCase {

    private final UnplannedGateway unplannedGateway;

    public DeleteUnplannedUseCaseImpl(UnplannedGateway unplannedGateway) {
        this.unplannedGateway = unplannedGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        UnplannedSupport.requireUnplanned(unplannedGateway, input.projectId(), input.unplannedId());
        unplannedGateway.delete(input.unplannedId());
    }
}