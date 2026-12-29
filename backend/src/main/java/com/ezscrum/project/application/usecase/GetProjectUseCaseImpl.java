package com.ezscrum.project.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.project.application.dto.ProjectDto;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class GetProjectUseCaseImpl implements GetProjectUseCase {

    private final ProjectDao projectDao;

    public GetProjectUseCaseImpl(ProjectDao projectDao) {
        this.projectDao = projectDao;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<ProjectDto> output) throws UsecaseException {
        output.setResult(ProjectDto.from(ProjectSupport.requireProject(projectDao, input.projectId())));
    }
}