package com.ezscrum.project.application.usecase;


import com.ezscrum.project.application.service.ProjectService.ProjectDto;
import com.ezscrum.project.application.service.ProjectService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class UpdateProjectUseCaseImpl implements UpdateProjectUseCase {

    private final ProjectService projectService;

    public UpdateProjectUseCaseImpl(ProjectService projectService) {
        this.projectService = projectService;
    }

    @Override
    public void execute(Input input, ResultOutput<ProjectDto> output) throws UsecaseException {
        output.setResult(projectService.updateProject(input.projectId(), input.comment(), input.manager(), input.attachFileSize()));
    }
}