package com.ezscrum.account.application.usecase;

import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;

public interface DeleteAccountUseCase extends Usecase<DeleteAccountUseCase.Input, VoidOutput, UsecaseException> {

    record Input(long accountId, long actingAccountId) implements com.ezscrum.shared.application.usecase.Input {
    }
}