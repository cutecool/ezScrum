package com.ezscrum.account.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountDao;
import com.ezscrum.account.application.dto.AccountDto;
import com.ezscrum.account.application.support.AccountSupport;
import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class SetSystemAdminUseCaseImpl implements SetSystemAdminUseCase {

    private final AccountDao accountDao;
    private final ProjectDao projectDao;

    public SetSystemAdminUseCaseImpl(AccountDao accountDao, ProjectDao projectDao) {
        this.accountDao = accountDao;
        this.projectDao = projectDao;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<AccountDto> output) throws UsecaseException {
        AccountSupport.requireAccount(accountDao, input.accountId());
        accountDao.deleteSystemRole(input.accountId());
        if (input.admin()) {
            accountDao.createSystemRole(input.accountId(), true);
        }
        output.setResult(AccountSupport.toDto(accountDao, projectDao, AccountSupport.requireAccount(accountDao, input.accountId())));
    }
}