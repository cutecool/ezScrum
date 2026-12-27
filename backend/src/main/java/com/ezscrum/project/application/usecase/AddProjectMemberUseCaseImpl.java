package com.ezscrum.project.application.usecase;

import org.springframework.stereotype.Service;

import java.util.List;
import com.ezscrum.project.application.service.ProjectService.ProjectMemberDto;
import com.ezscrum.account.domain.enums.RoleEnum;
import com.ezscrum.project.application.service.ProjectService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class AddProjectMemberUseCaseImpl implements AddProjectMemberUseCase {

    private final ProjectService projectService;

    public AddProjectMemberUseCaseImpl(ProjectService projectService) {
        this.projectService = projectService;
    }

    @Override
    public void execute(Input input, ResultOutput<List<ProjectMemberDto>> output) throws UsecaseException {
        output.setResult(projectService.addMemberRole(input.projectId(), input.accountId(), input.role()));
    }
}