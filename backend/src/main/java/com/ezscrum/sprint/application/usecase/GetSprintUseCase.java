package com.ezscrum.sprint.application.usecase;

import com.ezscrum.sprint.application.service.SprintService.SprintDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface GetSprintUseCase extends Usecase<GetSprintUseCase.Input, ResultOutput<SprintDto>, UsecaseException> {
    record Input(long projectId, long sprintId) implements com.ezscrum.shared.application.usecase.Input {}
}