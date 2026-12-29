package com.ezscrum.sprint.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.sprint.adapter.out.persistence.SprintGateway;
import com.ezscrum.sprint.application.support.SprintSupport;

public class DeleteSprintUseCaseImpl implements DeleteSprintUseCase {

    private final SprintGateway sprintGateway;

    public DeleteSprintUseCaseImpl(SprintGateway sprintGateway) {
        this.sprintGateway = sprintGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        SprintSupport.requireSprint(sprintGateway, input.projectId(), input.sprintId());
        sprintGateway.delete(input.sprintId());
    }
}