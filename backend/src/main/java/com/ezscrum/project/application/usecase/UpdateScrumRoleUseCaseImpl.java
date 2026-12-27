package com.ezscrum.project.application.usecase;

import org.springframework.stereotype.Service;

import com.ezscrum.account.domain.enums.RoleEnum;
import com.ezscrum.project.application.service.ProjectService.ScrumRoleDto;
import com.ezscrum.project.application.service.ProjectService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class UpdateScrumRoleUseCaseImpl implements UpdateScrumRoleUseCase {

    private final ProjectService projectService;

    public UpdateScrumRoleUseCaseImpl(ProjectService projectService) {
        this.projectService = projectService;
    }

    @Override
    public void execute(Input input, ResultOutput<ScrumRoleDto> output) throws UsecaseException {
        output.setResult(projectService.updateScrumRole(input.projectId(), input.role(), input.permissions()));
    }
}