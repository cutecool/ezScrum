package com.ezscrum.project.application.usecase;


import java.util.List;
import com.ezscrum.project.application.service.ProjectService.ProjectMemberDto;
import com.ezscrum.project.application.service.ProjectService;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class ListAvailableAccountsUseCaseImpl implements ListAvailableAccountsUseCase {

    private final ProjectService projectService;

    public ListAvailableAccountsUseCaseImpl(ProjectService projectService) {
        this.projectService = projectService;
    }

    @Override
    public void execute(Input input, ResultOutput<List<ProjectMemberDto>> output) throws UsecaseException {
        output.setResult(projectService.listAvailableAccounts(input.projectId()));
    }
}