package com.ezscrum.account.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountDao;
import com.ezscrum.account.application.dto.AccountDto;
import com.ezscrum.account.application.support.AccountSupport;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class UpdateAccountUseCaseImpl implements UpdateAccountUseCase {

    private final AccountDao accountDao;
    private final ProjectDao projectDao;

    public UpdateAccountUseCaseImpl(AccountDao accountDao, ProjectDao projectDao) {
        this.accountDao = accountDao;
        this.projectDao = projectDao;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<AccountDto> output) throws UsecaseException {
        AccountObject existing = AccountSupport.requireAccount(accountDao, input.accountId());
        if (input.nickName() != null) {
            existing.setNickName(input.nickName().trim());
        }
        if (input.email() != null) {
            existing.setEmail(input.email().trim());
        }
        if (input.enable() != null) {
            existing.setEnable(input.enable());
        }
        existing.setPassword(input.newPassword() != null && !input.newPassword().isEmpty() ? input.newPassword() : "");
        accountDao.update(existing);

        if (input.admin() != null) {
            accountDao.deleteSystemRole(input.accountId());
            if (input.admin()) {
                accountDao.createSystemRole(input.accountId(), true);
            }
        }
        output.setResult(AccountSupport.toDto(accountDao, projectDao, AccountSupport.requireAccount(accountDao, input.accountId())));
    }
}