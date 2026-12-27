package com.ezscrum.release.application.usecase;

import org.springframework.stereotype.Service;

import com.ezscrum.release.application.service.ReleaseService;
import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class DeleteReleaseUseCaseImpl implements DeleteReleaseUseCase {

    private final ReleaseService releaseService;

    public DeleteReleaseUseCaseImpl(ReleaseService releaseService) {
        this.releaseService = releaseService;
    }

    @Override
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        releaseService.deleteRelease(input.projectId(), input.releaseId());
    }
}