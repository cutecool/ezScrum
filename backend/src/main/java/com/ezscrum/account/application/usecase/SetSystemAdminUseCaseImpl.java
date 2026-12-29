package com.ezscrum.account.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.account.application.dto.AccountDto;
import com.ezscrum.account.application.support.AccountSupport;
import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class SetSystemAdminUseCaseImpl implements SetSystemAdminUseCase {

    private final AccountGateway accountGateway;
    private final ProjectGateway projectGateway;

    public SetSystemAdminUseCaseImpl(AccountGateway accountGateway, ProjectGateway projectGateway) {
        this.accountGateway = accountGateway;
        this.projectGateway = projectGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<AccountDto> output) throws UsecaseException {
        AccountSupport.requireAccount(accountGateway, input.accountId());
        accountGateway.deleteSystemRole(input.accountId());
        if (input.admin()) {
            accountGateway.createSystemRole(input.accountId(), true);
        }
        output.setResult(AccountSupport.toDto(accountGateway, projectGateway, AccountSupport.requireAccount(accountGateway, input.accountId())));
    }
}