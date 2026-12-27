package com.ezscrum.project.application.usecase;

import org.springframework.stereotype.Service;

import com.ezscrum.account.domain.enums.RoleEnum;
import com.ezscrum.project.application.service.ProjectService;
import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class RemoveProjectMemberUseCaseImpl implements RemoveProjectMemberUseCase {

    private final ProjectService projectService;

    public RemoveProjectMemberUseCaseImpl(ProjectService projectService) {
        this.projectService = projectService;
    }

    @Override
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        projectService.removeMemberRole(input.projectId(), input.accountId(), input.role());
    }
}