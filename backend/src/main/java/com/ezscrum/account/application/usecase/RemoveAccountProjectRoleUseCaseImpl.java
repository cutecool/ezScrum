package com.ezscrum.account.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.account.application.dto.AccountDto;
import com.ezscrum.account.application.support.AccountSupport;
import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class RemoveAccountProjectRoleUseCaseImpl implements RemoveAccountProjectRoleUseCase {

    private final AccountGateway accountGateway;
    private final ProjectGateway projectGateway;

    public RemoveAccountProjectRoleUseCaseImpl(AccountGateway accountGateway, ProjectGateway projectGateway) {
        this.accountGateway = accountGateway;
        this.projectGateway = projectGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<AccountDto> output) throws UsecaseException {
        AccountSupport.requireAccount(accountGateway, input.accountId());
        accountGateway.deleteProjectRole(input.projectId(), input.accountId(), input.role());
        output.setResult(AccountSupport.toDto(accountGateway, projectGateway, AccountSupport.requireAccount(accountGateway, input.accountId())));
    }
}