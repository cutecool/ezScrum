package com.ezscrum.account.application.usecase;

import java.util.Comparator;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountDao;
import com.ezscrum.account.application.dto.AccountDto;
import com.ezscrum.account.application.support.AccountSupport;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.shared.application.usecase.EmptyInput;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class ListAccountsUseCaseImpl implements ListAccountsUseCase {

    private final AccountDao accountDao;
    private final ProjectDao projectDao;

    public ListAccountsUseCaseImpl(AccountDao accountDao, ProjectDao projectDao) {
        this.accountDao = accountDao;
        this.projectDao = projectDao;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(EmptyInput input, ResultOutput<List<AccountDto>> output) throws UsecaseException {
        output.setResult(accountDao.getAllAccounts().stream()
                .sorted(Comparator.comparing(AccountObject::getDisplayName, String.CASE_INSENSITIVE_ORDER))
                .map(acc -> AccountSupport.toDto(accountDao, projectDao, acc))
                .toList());
    }
}