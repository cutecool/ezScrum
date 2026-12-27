package com.ezscrum.account.application.usecase;

import com.ezscrum.account.application.service.AccountService.AccountDto;
import com.ezscrum.account.domain.enums.RoleEnum;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface AssignAccountProjectRoleUseCase
        extends Usecase<AssignAccountProjectRoleUseCase.Input, ResultOutput<AccountDto>, UsecaseException> {

    record Input(long accountId, long projectId, RoleEnum role)
            implements com.ezscrum.shared.application.usecase.Input {
    }
}