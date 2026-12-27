package com.ezscrum.project.application.usecase;

import org.springframework.stereotype.Service;

import com.ezscrum.project.application.service.ProjectService;
import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class DeleteProjectUseCaseImpl implements DeleteProjectUseCase {

    private final ProjectService projectService;

    public DeleteProjectUseCaseImpl(ProjectService projectService) {
        this.projectService = projectService;
    }

    @Override
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        projectService.deleteProject(input.projectId());
    }
}