package com.ezscrum.pat.application.usecase;

import com.ezscrum.pat.application.dto.CreatedPatDto;
import com.ezscrum.pat.domain.enums.PatScope;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface CreatePatUseCase extends Usecase<CreatePatUseCase.Input, ResultOutput<CreatedPatDto>, UsecaseException> {

    record Input(long accountId, String name, PatScope scope, Integer expiresInDays)
            implements com.ezscrum.shared.application.usecase.Input {
    }
}