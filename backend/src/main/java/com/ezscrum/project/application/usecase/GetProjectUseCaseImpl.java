package com.ezscrum.project.application.usecase;


import com.ezscrum.project.application.service.ProjectService.ProjectDto;
import com.ezscrum.project.application.service.ProjectService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class GetProjectUseCaseImpl implements GetProjectUseCase {

    private final ProjectService projectService;

    public GetProjectUseCaseImpl(ProjectService projectService) {
        this.projectService = projectService;
    }

    @Override
    public void execute(Input input, ResultOutput<ProjectDto> output) throws UsecaseException {
        output.setResult(projectService.getProject(input.projectId()));
    }
}