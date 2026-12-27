package com.ezscrum.unplanned.application.usecase;

import org.springframework.stereotype.Service;

import com.ezscrum.unplanned.application.service.UnplannedService;
import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class DeleteUnplannedUseCaseImpl implements DeleteUnplannedUseCase {

    private final UnplannedService unplannedService;

    public DeleteUnplannedUseCaseImpl(UnplannedService unplannedService) {
        this.unplannedService = unplannedService;
    }

    @Override
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        unplannedService.deleteUnplanned(input.projectId(), input.unplannedId());
    }
}