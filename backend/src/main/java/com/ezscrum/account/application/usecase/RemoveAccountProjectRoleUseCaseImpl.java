package com.ezscrum.account.application.usecase;


import com.ezscrum.account.application.service.AccountService;
import com.ezscrum.account.application.service.AccountService.AccountDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class RemoveAccountProjectRoleUseCaseImpl implements RemoveAccountProjectRoleUseCase {

    private final AccountService accountService;

    public RemoveAccountProjectRoleUseCaseImpl(AccountService accountService) {
        this.accountService = accountService;
    }

    @Override
    public void execute(Input input, ResultOutput<AccountDto> output) throws UsecaseException {
        output.setResult(accountService.removeProjectRole(input.accountId(), input.projectId(), input.role()));
    }
}