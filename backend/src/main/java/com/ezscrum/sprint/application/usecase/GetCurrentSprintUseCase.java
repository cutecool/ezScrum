package com.ezscrum.sprint.application.usecase;

import com.ezscrum.sprint.application.service.SprintService.SprintDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface GetCurrentSprintUseCase extends Usecase<GetCurrentSprintUseCase.Input, ResultOutput<SprintDto>, UsecaseException> {
    record Input(long projectId) implements com.ezscrum.shared.application.usecase.Input {}
}