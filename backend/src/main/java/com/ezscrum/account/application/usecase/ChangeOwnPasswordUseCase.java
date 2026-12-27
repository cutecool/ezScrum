package com.ezscrum.account.application.usecase;

import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;

public interface ChangeOwnPasswordUseCase extends Usecase<ChangeOwnPasswordUseCase.Input, VoidOutput, UsecaseException> {

    record Input(long accountId, String currentPassword, String newPassword)
            implements com.ezscrum.shared.application.usecase.Input {
    }
}