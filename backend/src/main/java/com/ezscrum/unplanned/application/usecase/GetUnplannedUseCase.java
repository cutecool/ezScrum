package com.ezscrum.unplanned.application.usecase;

import com.ezscrum.unplanned.application.service.UnplannedService.UnplannedDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface GetUnplannedUseCase extends Usecase<GetUnplannedUseCase.Input, ResultOutput<UnplannedDto>, UsecaseException> {
    record Input(long projectId, long unplannedId) implements com.ezscrum.shared.application.usecase.Input {}
}