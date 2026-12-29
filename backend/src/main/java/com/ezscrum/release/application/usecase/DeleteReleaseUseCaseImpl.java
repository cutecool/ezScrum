package com.ezscrum.release.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.release.adapter.out.persistence.ReleaseGateway;
import com.ezscrum.release.application.support.ReleaseSupport;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;

public class DeleteReleaseUseCaseImpl implements DeleteReleaseUseCase {

    private final ReleaseGateway releaseGateway;

    public DeleteReleaseUseCaseImpl(ReleaseGateway releaseGateway) {
        this.releaseGateway = releaseGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        ReleaseSupport.requireRelease(releaseGateway, input.projectId(), input.releaseId());
        releaseGateway.delete(input.releaseId());
    }
}