package com.ezscrum.account.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountDao;
import com.ezscrum.account.application.dto.AccountDto;
import com.ezscrum.account.application.support.AccountSupport;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class GetAccountUseCaseImpl implements GetAccountUseCase {

    private final AccountDao accountDao;
    private final ProjectDao projectDao;

    public GetAccountUseCaseImpl(AccountDao accountDao, ProjectDao projectDao) {
        this.accountDao = accountDao;
        this.projectDao = projectDao;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(Input input, ResultOutput<AccountDto> output) throws UsecaseException {
        AccountObject account = AccountSupport.requireAccount(accountDao, input.accountId());
        output.setResult(AccountSupport.toDto(accountDao, projectDao, account));
    }
}