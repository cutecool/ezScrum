package com.ezscrum.account.application.usecase;


import com.ezscrum.account.application.service.AccountService;
import com.ezscrum.account.application.service.AccountService.AccountDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class UpdateAccountUseCaseImpl implements UpdateAccountUseCase {

    private final AccountService accountService;

    public UpdateAccountUseCaseImpl(AccountService accountService) {
        this.accountService = accountService;
    }

    @Override
    public void execute(Input input, ResultOutput<AccountDto> output) throws UsecaseException {
        output.setResult(accountService.updateAccount(
                input.accountId(), input.nickName(), input.email(),
                input.enable(), input.newPassword(), input.admin()));
    }
}