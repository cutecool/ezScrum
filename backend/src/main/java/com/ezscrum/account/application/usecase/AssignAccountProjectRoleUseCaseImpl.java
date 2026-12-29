package com.ezscrum.account.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.account.application.dto.AccountDto;
import com.ezscrum.account.application.support.AccountSupport;
import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.project.application.support.ProjectSupport;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class AssignAccountProjectRoleUseCaseImpl implements AssignAccountProjectRoleUseCase {

    private final AccountGateway accountGateway;
    private final ProjectGateway projectGateway;

    public AssignAccountProjectRoleUseCaseImpl(AccountGateway accountGateway, ProjectGateway projectGateway) {
        this.accountGateway = accountGateway;
        this.projectGateway = projectGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<AccountDto> output) throws UsecaseException {
        AccountSupport.requireAccount(accountGateway, input.accountId());
        ProjectSupport.requireProject(projectGateway, input.projectId());
        boolean alreadyHas = accountGateway.getProjectRoles(input.accountId()).stream()
                .anyMatch(r -> r.getProjectId() == input.projectId() && r.getRole() == input.role());
        if (!alreadyHas) {
            accountGateway.createProjectRole(input.projectId(), input.accountId(), input.role());
        }
        output.setResult(AccountSupport.toDto(accountGateway, projectGateway, AccountSupport.requireAccount(accountGateway, input.accountId())));
    }
}