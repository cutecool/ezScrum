package com.ezscrum.unplanned.application.usecase;


import java.util.List;
import com.ezscrum.unplanned.application.service.UnplannedService.UnplannedDto;
import com.ezscrum.unplanned.application.service.UnplannedService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class ListUnplannedUseCaseImpl implements ListUnplannedUseCase {

    private final UnplannedService unplannedService;

    public ListUnplannedUseCaseImpl(UnplannedService unplannedService) {
        this.unplannedService = unplannedService;
    }

    @Override
    public void execute(Input input, ResultOutput<List<UnplannedDto>> output) throws UsecaseException {
        output.setResult(unplannedService.listUnplanned(input.projectId(), input.sprintId()));
    }
}