package com.ezscrum.project.application.usecase;

import org.springframework.stereotype.Service;

import java.util.List;
import com.ezscrum.project.application.service.ProjectService.ScrumRoleDto;
import com.ezscrum.project.application.service.ProjectService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class ListScrumRolesUseCaseImpl implements ListScrumRolesUseCase {

    private final ProjectService projectService;

    public ListScrumRolesUseCaseImpl(ProjectService projectService) {
        this.projectService = projectService;
    }

    @Override
    public void execute(Input input, ResultOutput<List<ScrumRoleDto>> output) throws UsecaseException {
        output.setResult(projectService.listScrumRoles(input.projectId()));
    }
}