package com.ezscrum.pat.application.usecase;

import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;
import com.ezscrum.shared.application.usecase.VoidOutput;

public interface RevokePatUseCase extends Usecase<RevokePatUseCase.Input, VoidOutput, UsecaseException> {

    record Input(long patId, long actingAccountId, boolean isSystemAdmin)
            implements com.ezscrum.shared.application.usecase.Input {
    }
}