package com.ezscrum.account.application.usecase;

import com.ezscrum.account.application.service.AccountService.AccountDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface UpdateAccountUseCase extends Usecase<UpdateAccountUseCase.Input, ResultOutput<AccountDto>, UsecaseException> {

    record Input(
            long accountId,
            String nickName,
            String email,
            Boolean enable,
            String newPassword,
            Boolean admin
    ) implements com.ezscrum.shared.application.usecase.Input {
    }
}