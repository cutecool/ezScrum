package com.ezscrum.account.application.usecase;

import java.util.Comparator;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.account.application.dto.AccountDto;
import com.ezscrum.account.application.support.AccountSupport;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.shared.application.usecase.EmptyInput;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class ListAccountsUseCaseImpl implements ListAccountsUseCase {

    private final AccountGateway accountGateway;
    private final ProjectGateway projectGateway;

    public ListAccountsUseCaseImpl(AccountGateway accountGateway, ProjectGateway projectGateway) {
        this.accountGateway = accountGateway;
        this.projectGateway = projectGateway;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(EmptyInput input, ResultOutput<List<AccountDto>> output) throws UsecaseException {
        output.setResult(accountGateway.getAllAccounts().stream()
                .sorted(Comparator.comparing(AccountObject::getDisplayName, String.CASE_INSENSITIVE_ORDER))
                .map(acc -> AccountSupport.toDto(accountGateway, projectGateway, acc))
                .toList());
    }
}