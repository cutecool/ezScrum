package com.ezscrum.account.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.account.application.support.AccountSupport;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;
import com.ezscrum.shared.domain.exception.ConflictException;

public class DeleteAccountUseCaseImpl implements DeleteAccountUseCase {

    private final AccountGateway accountGateway;

    public DeleteAccountUseCaseImpl(AccountGateway accountGateway) {
        this.accountGateway = accountGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        if (input.accountId() == input.actingAccountId()) {
            throw new ConflictException("Cannot delete the currently authenticated account");
        }
        AccountSupport.requireAccount(accountGateway, input.accountId());
        accountGateway.delete(input.accountId());
    }
}