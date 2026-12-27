package com.ezscrum.release.application.usecase;

import org.springframework.stereotype.Service;

import com.ezscrum.release.application.service.ReleaseService.ReleaseDto;
import com.ezscrum.release.application.service.ReleaseService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class UpdateReleaseUseCaseImpl implements UpdateReleaseUseCase {

    private final ReleaseService releaseService;

    public UpdateReleaseUseCaseImpl(ReleaseService releaseService) {
        this.releaseService = releaseService;
    }

    @Override
    public void execute(Input input, ResultOutput<ReleaseDto> output) throws UsecaseException {
        output.setResult(releaseService.updateRelease(input.projectId(), input.releaseId(), input.name(), input.description(), input.startDate(), input.dueDate()));
    }
}