package com.ezscrum.sprint.application.usecase;

import java.util.List;
import com.ezscrum.sprint.application.service.SprintService.SprintDto;
import com.ezscrum.shared.application.usecase.ResultOutput;
import com.ezscrum.shared.application.usecase.Usecase;
import com.ezscrum.shared.application.usecase.UsecaseException;

public interface MoveSprintUseCase extends Usecase<MoveSprintUseCase.Input, ResultOutput<List<SprintDto>>, UsecaseException> {
    record Input(long projectId, long oldSprintId, long newSprintId) implements com.ezscrum.shared.application.usecase.Input {}
}