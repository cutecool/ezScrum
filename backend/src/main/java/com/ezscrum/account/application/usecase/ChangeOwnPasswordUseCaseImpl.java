package com.ezscrum.account.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.account.application.support.AccountSupport;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;

public class ChangeOwnPasswordUseCaseImpl implements ChangeOwnPasswordUseCase {

    private final AccountGateway accountGateway;

    public ChangeOwnPasswordUseCaseImpl(AccountGateway accountGateway) {
        this.accountGateway = accountGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        AccountObject existing = AccountSupport.requireAccount(accountGateway, input.accountId());
        AccountObject confirmed = accountGateway.confirmAccount(existing.getUsername(), input.currentPassword());
        if (confirmed == null) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        existing.setPassword(input.newPassword());
        accountGateway.update(existing);
    }
}