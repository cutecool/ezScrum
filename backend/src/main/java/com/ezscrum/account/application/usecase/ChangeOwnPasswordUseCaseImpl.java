package com.ezscrum.account.application.usecase;

import org.springframework.stereotype.Service;

import com.ezscrum.account.application.service.AccountService;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;

@Service
public class ChangeOwnPasswordUseCaseImpl implements ChangeOwnPasswordUseCase {

    private final AccountService accountService;

    public ChangeOwnPasswordUseCaseImpl(AccountService accountService) {
        this.accountService = accountService;
    }

    @Override
    public void execute(Input input, VoidOutput output) throws UsecaseException {
        accountService.changeOwnPassword(input.accountId(), input.currentPassword(), input.newPassword());
    }
}