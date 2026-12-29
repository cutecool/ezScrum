package com.ezscrum.account.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountDao;
import com.ezscrum.account.application.dto.AccountDto;
import com.ezscrum.account.application.support.AccountSupport;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.domain.exception.ConflictException;

public class CreateAccountUseCaseImpl implements CreateAccountUseCase {

    private final AccountDao accountDao;
    private final ProjectDao projectDao;

    public CreateAccountUseCaseImpl(AccountDao accountDao, ProjectDao projectDao) {
        this.accountDao = accountDao;
        this.projectDao = projectDao;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<AccountDto> output) throws UsecaseException {
        String trimmedUsername = input.username().trim();
        if (accountDao.get(trimmedUsername) != null) {
            throw new ConflictException("Account username already exists: " + trimmedUsername);
        }
        AccountObject account = new AccountObject(trimmedUsername)
                .setNickName(input.nickName() != null && !input.nickName().isBlank() ? input.nickName().trim() : trimmedUsername)
                .setEmail(input.email() != null ? input.email().trim() : "")
                .setPassword(input.password())
                .setEnable(input.enable());
        long id = accountDao.create(account);
        if (input.admin()) {
            accountDao.createSystemRole(id, true);
        }
        output.setResult(AccountSupport.toDto(accountDao, projectDao, AccountSupport.requireAccount(accountDao, id)));
    }
}