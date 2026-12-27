package com.ezscrum.unplanned.application.usecase;

import org.springframework.stereotype.Service;

import java.util.List;
import com.ezscrum.unplanned.application.service.UnplannedService.UnplannedDto;
import com.ezscrum.unplanned.domain.enums.UnplannedStatus;
import com.ezscrum.unplanned.application.service.UnplannedService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class UpdateUnplannedUseCaseImpl implements UpdateUnplannedUseCase {

    private final UnplannedService unplannedService;

    public UpdateUnplannedUseCaseImpl(UnplannedService unplannedService) {
        this.unplannedService = unplannedService;
    }

    @Override
    public void execute(Input input, ResultOutput<UnplannedDto> output) throws UsecaseException {
        output.setResult(unplannedService.updateUnplanned(input.projectId(), input.unplannedId(), input.sprintId(), input.name(), input.handlerId(), input.estimation(), input.actual(), input.status(), input.notes(), input.partnerIds()));
    }
}