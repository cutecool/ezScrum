package com.ezscrum.account.application.usecase;

import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountGateway;
import com.ezscrum.account.application.dto.AccountDto;
import com.ezscrum.account.application.support.AccountSupport;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.project.adapter.out.persistence.ProjectGateway;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.UsecaseException;

public class UpdateAccountUseCaseImpl implements UpdateAccountUseCase {

    private final AccountGateway accountGateway;
    private final ProjectGateway projectGateway;

    public UpdateAccountUseCaseImpl(AccountGateway accountGateway, ProjectGateway projectGateway) {
        this.accountGateway = accountGateway;
        this.projectGateway = projectGateway;
    }

    @Override
    @Transactional
    public void execute(Input input, ResultOutput<AccountDto> output) throws UsecaseException {
        AccountObject existing = AccountSupport.requireAccount(accountGateway, input.accountId());
        if (input.nickName() != null) {
            existing.setNickName(input.nickName().trim());
        }
        if (input.email() != null) {
            existing.setEmail(input.email().trim());
        }
        if (input.enable() != null) {
            existing.setEnable(input.enable());
        }
        existing.setPassword(input.newPassword() != null && !input.newPassword().isEmpty() ? input.newPassword() : "");
        accountGateway.update(existing);

        if (input.admin() != null) {
            accountGateway.deleteSystemRole(input.accountId());
            if (input.admin()) {
                accountGateway.createSystemRole(input.accountId(), true);
            }
        }
        output.setResult(AccountSupport.toDto(accountGateway, projectGateway, AccountSupport.requireAccount(accountGateway, input.accountId())));
    }
}