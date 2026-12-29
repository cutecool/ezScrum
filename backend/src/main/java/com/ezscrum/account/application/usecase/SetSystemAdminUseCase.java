package com.ezscrum.account.application.usecase;

import com.ezscrum.account.application.dto.AccountDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface SetSystemAdminUseCase extends Usecase<SetSystemAdminUseCase.Input, ResultOutput<AccountDto>, UsecaseException> {

    record Input(long accountId, boolean admin) implements com.ezscrum.shared.application.usecase.Input {
    }
}