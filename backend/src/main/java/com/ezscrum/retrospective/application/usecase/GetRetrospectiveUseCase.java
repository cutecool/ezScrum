package com.ezscrum.retrospective.application.usecase;

import com.ezscrum.retrospective.application.service.RetrospectiveService.RetrospectiveDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface GetRetrospectiveUseCase extends Usecase<GetRetrospectiveUseCase.Input, ResultOutput<RetrospectiveDto>, UsecaseException> {
    record Input(long projectId, long retroId) implements com.ezscrum.shared.application.usecase.Input {}
}