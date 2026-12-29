package com.ezscrum.project.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.project.application.dto.ProjectDto;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class GetProjectUseCaseImpl implements GetProjectUseCase {

    private final ProjectGateway projectGateway;

    public GetProjectUseCaseImpl(ProjectGateway projectGateway) {
        this.projectGateway = projectGateway;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<ProjectDto> output) throws UsecaseException {
        output.setResult(ProjectDto.from(ProjectSupport.requireProject(projectGateway, input.projectId())));
    }
}