package com.ezscrum.project.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;

public class RemoveProjectMemberUseCaseImpl implements RemoveProjectMemberUseCase {

    private final ProjectGateway projectGateway;
    private final AccountGateway accountGateway;

    public RemoveProjectMemberUseCaseImpl(ProjectGateway projectGateway, AccountGateway accountGateway) {
        this.projectGateway = projectGateway;
        this.accountGateway = accountGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        ProjectSupport.requireProject(projectGateway, input.projectId());
        accountGateway.deleteProjectRole(input.projectId(), input.accountId(), input.role());
    }
}