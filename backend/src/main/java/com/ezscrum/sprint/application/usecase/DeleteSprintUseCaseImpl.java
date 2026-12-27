package com.ezscrum.sprint.application.usecase;


import com.ezscrum.sprint.application.service.SprintService;
import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class DeleteSprintUseCaseImpl implements DeleteSprintUseCase {

    private final SprintService sprintService;

    public DeleteSprintUseCaseImpl(SprintService sprintService) {
        this.sprintService = sprintService;
    }

    @Override
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        sprintService.deleteSprint(input.projectId(), input.sprintId());
    }
}