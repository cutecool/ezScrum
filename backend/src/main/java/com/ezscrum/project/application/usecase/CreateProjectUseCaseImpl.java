package com.ezscrum.project.application.usecase;


import com.ezscrum.project.application.service.ProjectService.ProjectDto;
import com.ezscrum.project.application.service.ProjectService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class CreateProjectUseCaseImpl implements CreateProjectUseCase {

    private final ProjectService projectService;

    public CreateProjectUseCaseImpl(ProjectService projectService) {
        this.projectService = projectService;
    }

    @Override
    public void execute(Input input, ResultOutput<ProjectDto> output) throws UsecaseException {
        output.setResult(projectService.createProject(input.name(), input.comment(), input.manager(), input.attachFileSize()));
    }
}