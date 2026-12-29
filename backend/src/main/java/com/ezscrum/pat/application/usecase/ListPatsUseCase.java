package com.ezscrum.pat.application.usecase;

import java.util.List;

import com.ezscrum.pat.application.dto.PatDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface ListPatsUseCase extends Usecase<ListPatsUseCase.Input, ResultOutput<List<PatDto>>, UsecaseException> {

    record Input(long accountId) implements com.ezscrum.shared.application.usecase.Input {
    }
}