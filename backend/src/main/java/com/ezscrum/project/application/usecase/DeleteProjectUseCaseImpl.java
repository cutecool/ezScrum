package com.ezscrum.project.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;

public class DeleteProjectUseCaseImpl implements DeleteProjectUseCase {

    private final ProjectDao projectDao;

    public DeleteProjectUseCaseImpl(ProjectDao projectDao) {
        this.projectDao = projectDao;
    }

    @Override
    @Transactional
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        ProjectSupport.requireProject(projectDao, input.projectId());
        projectDao.delete(input.projectId());
    }
}