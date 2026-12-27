package com.ezscrum.account.application.usecase;

import org.springframework.stereotype.Service;

import com.ezscrum.account.application.service.AccountService;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;

@Service
public class DeleteAccountUseCaseImpl implements DeleteAccountUseCase {

    private final AccountService accountService;

    public DeleteAccountUseCaseImpl(AccountService accountService) {
        this.accountService = accountService;
    }

    @Override
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        accountService.deleteAccount(input.accountId(), input.actingAccountId());
    }
}