package com.ezscrum.account.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.account.application.dto.AccountDto;
import com.ezscrum.account.application.support.AccountSupport;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class GetAccountUseCaseImpl implements GetAccountUseCase {

    private final AccountGateway accountGateway;
    private final ProjectGateway projectGateway;

    public GetAccountUseCaseImpl(AccountGateway accountGateway, ProjectGateway projectGateway) {
        this.accountGateway = accountGateway;
        this.projectGateway = projectGateway;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<AccountDto> output) throws UsecaseException {
        AccountObject account = AccountSupport.requireAccount(accountGateway, input.accountId());
        output.setResult(AccountSupport.toDto(accountGateway, projectGateway, account));
    }
}