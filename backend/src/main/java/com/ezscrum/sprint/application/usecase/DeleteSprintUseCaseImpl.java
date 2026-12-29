package com.ezscrum.sprint.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.sprint.adapter.out.persistence.SprintDao;
import com.ezscrum.sprint.application.support.SprintSupport;

public class DeleteSprintUseCaseImpl implements DeleteSprintUseCase {

    private final SprintDao sprintDao;

    public DeleteSprintUseCaseImpl(SprintDao sprintDao) {
        this.sprintDao = sprintDao;
    }

    @Override
    @Transactional
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        SprintSupport.requireSprint(sprintDao, input.projectId(), input.sprintId());
        sprintDao.delete(input.sprintId());
    }
}