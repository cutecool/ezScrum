package com.ezscrum.unplanned.application.usecase;


import com.ezscrum.unplanned.application.service.UnplannedService.UnplannedDto;
import com.ezscrum.unplanned.application.service.UnplannedService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class GetUnplannedUseCaseImpl implements GetUnplannedUseCase {

    private final UnplannedService unplannedService;

    public GetUnplannedUseCaseImpl(UnplannedService unplannedService) {
        this.unplannedService = unplannedService;
    }

    @Override
    public void execute(Input input, ResultOutput<UnplannedDto> output) throws UsecaseException {
        output.setResult(unplannedService.getUnplanned(input.projectId(), input.unplannedId()));
    }
}