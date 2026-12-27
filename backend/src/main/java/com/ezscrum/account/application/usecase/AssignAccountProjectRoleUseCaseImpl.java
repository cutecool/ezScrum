package com.ezscrum.account.application.usecase;

import org.springframework.stereotype.Service;

import com.ezscrum.account.application.service.AccountService;
import com.ezscrum.account.application.service.AccountService.AccountDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

@Service
public class AssignAccountProjectRoleUseCaseImpl implements AssignAccountProjectRoleUseCase {

    private final AccountService accountService;

    public AssignAccountProjectRoleUseCaseImpl(AccountService accountService) {
        this.accountService = accountService;
    }

    @Override
    public void execute(Input input, ResultOutput<AccountDto> output) throws UsecaseException {
        output.setResult(accountService.assignProjectRole(input.accountId(), input.projectId(), input.role()));
    }
}