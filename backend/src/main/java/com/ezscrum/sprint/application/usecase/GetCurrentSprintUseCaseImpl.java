package com.ezscrum.sprint.application.usecase;

import org.springframework.stereotype.Service;

import com.ezscrum.sprint.application.service.SprintService.SprintDto;
import com.ezscrum.sprint.application.service.SprintService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class GetCurrentSprintUseCaseImpl implements GetCurrentSprintUseCase {

    private final SprintService sprintService;

    public GetCurrentSprintUseCaseImpl(SprintService sprintService) {
        this.sprintService = sprintService;
    }

    @Override
    public void execute(Input input, ResultOutput<SprintDto> output) throws UsecaseException {
        output.setResult(sprintService.getCurrentOrLatestSprint(input.projectId()));
    }
}