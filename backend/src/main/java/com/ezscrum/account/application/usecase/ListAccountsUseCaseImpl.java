package com.ezscrum.account.application.usecase;

import java.util.List;

import org.springframework.stereotype.Service;

import com.ezscrum.account.application.service.AccountService;
import com.ezscrum.account.application.service.AccountService.AccountDto;
import com.ezscrum.shared.application.usecase.EmptyInput;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class ListAccountsUseCaseImpl implements ListAccountsUseCase {

    private final AccountService accountService;

    public ListAccountsUseCaseImpl(AccountService accountService) {
        this.accountService = accountService;
    }

    @Override
    public void execute(EmptyInput input, ResultOutput<List<AccountDto>> output) throws UsecaseException {
        output.setResult(accountService.listAccounts());
    }
}