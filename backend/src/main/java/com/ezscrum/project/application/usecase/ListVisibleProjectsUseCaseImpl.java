package com.ezscrum.project.application.usecase;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import com.ezscrum.project.application.service.ProjectService.ProjectDto;
import com.ezscrum.project.application.service.ProjectService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class ListVisibleProjectsUseCaseImpl implements ListVisibleProjectsUseCase {

    private final ProjectService projectService;

    public ListVisibleProjectsUseCaseImpl(ProjectService projectService) {
        this.projectService = projectService;
    }

    @Override
    public void execute(Input input, ResultOutput<List<ProjectDto>> output) throws UsecaseException {
        output.setResult(projectService.listVisibleProjects(input.isSystemAdmin(), input.allowedProjectIds()));
    }
}