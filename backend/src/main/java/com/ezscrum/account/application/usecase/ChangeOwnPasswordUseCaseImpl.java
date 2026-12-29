package com.ezscrum.account.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountDao;
import com.ezscrum.account.application.support.AccountSupport;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;

public class ChangeOwnPasswordUseCaseImpl implements ChangeOwnPasswordUseCase {

    private final AccountDao accountDao;

    public ChangeOwnPasswordUseCaseImpl(AccountDao accountDao) {
        this.accountDao = accountDao;
    }

    @Override
    @Transactional
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        AccountObject existing = AccountSupport.requireAccount(accountDao, input.accountId());
        AccountObject confirmed = accountDao.confirmAccount(existing.getUsername(), input.currentPassword());
        if (confirmed == null) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        existing.setPassword(input.newPassword());
        accountDao.update(existing);
    }
}