package com.ezscrum.project.application.usecase;

import org.springframework.stereotype.Service;

import com.ezscrum.project.application.service.ProjectService.ProjectDto;
import com.ezscrum.project.application.service.ProjectService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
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