package com.ezscrum.account.application.usecase;

import com.ezscrum.account.application.service.AccountService.AccountDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface CreateAccountUseCase extends Usecase<CreateAccountUseCase.Input, ResultOutput<AccountDto>, UsecaseException> {

    record Input(
            String username,
            String nickName,
            String email,
            String password,
            boolean enable,
            boolean admin
    ) implements com.ezscrum.shared.application.usecase.Input {
    }
}