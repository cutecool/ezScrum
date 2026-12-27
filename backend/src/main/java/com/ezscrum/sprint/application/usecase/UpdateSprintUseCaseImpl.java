package com.ezscrum.sprint.application.usecase;

import org.springframework.stereotype.Service;

import com.ezscrum.sprint.application.service.SprintService.SprintDto;
import com.ezscrum.sprint.application.service.SprintService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class UpdateSprintUseCaseImpl implements UpdateSprintUseCase {

    private final SprintService sprintService;

    public UpdateSprintUseCaseImpl(SprintService sprintService) {
        this.sprintService = sprintService;
    }

    @Override
    public void execute(Input input, ResultOutput<SprintDto> output) throws UsecaseException {
        output.setResult(sprintService.updateSprint(input.projectId(), input.sprintId(), input.goal(), input.interval(), input.members(), input.availableHours(), input.focusFactor(), input.startDate(), input.endDate(), input.demoDate(), input.demoPlace(), input.dailyInfo()));
    }
}