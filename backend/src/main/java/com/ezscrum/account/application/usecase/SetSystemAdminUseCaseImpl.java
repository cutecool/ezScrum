package com.ezscrum.account.application.usecase;


import com.ezscrum.account.application.service.AccountService;
import com.ezscrum.account.application.service.AccountService.AccountDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class SetSystemAdminUseCaseImpl implements SetSystemAdminUseCase {

    private final AccountService accountService;

    public SetSystemAdminUseCaseImpl(AccountService accountService) {
        this.accountService = accountService;
    }

    @Override
    public void execute(Input input, ResultOutput<AccountDto> output) throws UsecaseException {
        output.setResult(accountService.setSystemAdmin(input.accountId(), input.admin()));
    }
}