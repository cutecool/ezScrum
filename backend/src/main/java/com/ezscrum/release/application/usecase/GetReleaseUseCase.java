package com.ezscrum.release.application.usecase;

import com.ezscrum.release.application.service.ReleaseService.ReleaseDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface GetReleaseUseCase extends Usecase<GetReleaseUseCase.Input, ResultOutput<ReleaseDto>, UsecaseException> {
    record Input(long projectId, long releaseId) implements com.ezscrum.shared.application.usecase.Input {}
}